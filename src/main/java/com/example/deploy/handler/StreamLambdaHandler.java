package com.example.deploy.handler;

import com.amazonaws.serverless.exceptions.ContainerInitializationException;
import com.amazonaws.serverless.proxy.model.AwsProxyRequest;
import com.amazonaws.serverless.proxy.model.AwsProxyResponse;
import com.amazonaws.serverless.proxy.spring.SpringBootLambdaContainerHandler;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestStreamHandler;
import com.example.deploy.DeployApplication;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class StreamLambdaHandler implements RequestStreamHandler {
    private static final SpringBootLambdaContainerHandler<AwsProxyRequest, AwsProxyResponse> handler;

    // Se ejecuta una vez por entorno de ejecución (arranque en frío): levanta Spring Boot y lo reutilizan las invocaciones siguientes.
    static {
        try {
            handler = SpringBootLambdaContainerHandler.getAwsProxyHandler(DeployApplication.class);
        } catch (ContainerInitializationException e) {
            // Spring todavía no arrancó, así que ningún @ControllerAdvice puede manejar esto.
            // Se conserva la causa para que el error de inicio quede completo en CloudWatch.
            throw new IllegalStateException("No se pudo iniciar Spring Boot", e);
        }
    }

    @Override
    public void handleRequest(InputStream inputStream, OutputStream outputStream, Context context)
            throws IOException {
        handler.proxyStream(inputStream, outputStream, context);
    }
}
