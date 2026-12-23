/*
 * SPDX-FileCopyrightText: The devcontainer.java Authors
 * SPDX-License-Identifier: 0BSD
 */
package wtf.metio.devcontainer;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.exc.MismatchedInputException;

public final class GpuDeserializer extends StdDeserializer<Gpu> {

    private static final String OPTIONAL = "optional";

    public GpuDeserializer() {
        this(Gpu.class);
    }

    public GpuDeserializer(final Class<?> vc) {
        super(vc);
    }

    @Override
    public Gpu deserialize(final JsonParser parser, final DeserializationContext context)
            throws JacksonException {
        final JsonNode node = context.readTree(parser);
        if (node.isBoolean()) {
            return new Gpu(node.booleanValue(), null, null);
        } else if (node.isString()) {
            final String value = node.stringValue();
            if (OPTIONAL.equals(value)) {
                return new Gpu(null, OPTIONAL, null);
            }
            throw context.weirdStringException(value, Gpu.class, "only the string \"optional\" is accepted");
        } else if (node.isObject()) {
            return new Gpu(null, null, context.readTreeAsValue(node, GpuRequirements.class));
        }

        throw MismatchedInputException.from(parser, Gpu.class, "Cannot deserialize given input to Gpu");
    }

}
