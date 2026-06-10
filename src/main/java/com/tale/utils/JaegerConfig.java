package com.tale.utils;

import io.jaegertracing.Configuration;
import io.jaegertracing.Configuration.ReporterConfiguration;
import io.jaegertracing.Configuration.SamplerConfiguration;
import io.jaegertracing.internal.reporters.RemoteReporter;
import io.jaegertracing.internal.senders.UdpSender;
import io.opentracing.Tracer;

public class JaegerConfig {

    private static final String SERVICE_NAME = "tale-blog";

    public static Tracer initTracer() {
        SamplerConfiguration samplerConfig = SamplerConfiguration.fromEnv()
                .withType("const")
                .withParam(1);

        ReporterConfiguration reporterConfig = ReporterConfiguration.fromEnv()
                .withLogSpans(true);

        Configuration config = new Configuration(SERVICE_NAME)
                .withSampler(samplerConfig)
                .withReporter(reporterConfig);

        return config.getTracer();
    }

    public static Tracer initTracer(String agentHost, int agentPort) {
        SamplerConfiguration samplerConfig = SamplerConfiguration.fromEnv()
                .withType("const")
                .withParam(1);

        ReporterConfiguration reporterConfig = ReporterConfiguration.fromEnv()
                .withSender(new ReporterConfiguration.SenderConfiguration()
                        .withAgentHost(agentHost)
                        .withAgentPort(agentPort))
                .withLogSpans(true);

        Configuration config = new Configuration(SERVICE_NAME)
                .withSampler(samplerConfig)
                .withReporter(reporterConfig);

        return config.getTracer();
    }
}