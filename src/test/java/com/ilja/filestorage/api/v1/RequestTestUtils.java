package com.ilja.filestorage.api.v1;

import org.mockito.Mockito;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.mockito.Mockito.lenient;

public class RequestTestUtils {

    public static HttpServletRequest createRequestWithBody(String jsonBody, String pathInfo) {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        lenient().when(request.getPathInfo()).thenReturn(pathInfo);
        try {
            lenient().when(request.getInputStream()).thenReturn(createServletInputStream(jsonBody));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return request;
    }

    public static HttpServletRequest createRequestWithoutBody(String pathInfo) {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        lenient().when(request.getPathInfo()).thenReturn(pathInfo);
        return request;
    }

    private static ServletInputStream createServletInputStream(String json) {
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes());
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return true;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener listener) {
            }

            @Override
            public int read() throws IOException {
                return bais.read();
            }
        };
    }
}