package com.example.lb;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpRequestParser{

    public record ParsedRequest(
        String method,
        String path,
        String version,
        Map<String, String> headers
    ){}

    public static ParsedRequest parse(InputStream input) throws IOException{
        //read the req line
        String requestLine = readLine(input);

        if(requestLine == null || requestLine.isEmpty()){
            throw new IOException("Missing HTTP request line");
        }

        String[] parts = requestLine.split(" ");
        if(parts.length < 3){
            throw new IOException("Malformed request line: " + requestLine);
        }
        String method = parts[0];
        String path = parts[1];
        String version = parts[2];

        //read headers until an empty line
        Map<String, String> headers = new LinkedHashMap<>();
        String line;
        while((line = readLine(input)) != null && !line.isEmpty()){
            int colonIndex = line.indexOf(":");
            if(colonIndex > 0){
                String name = line.substring(0, colonIndex).trim();
                String value = line.substring(colonIndex + 1).trim();

                headers.put(name, value);
            }
        }
        return new ParsedRequest(method, path, version, headers);
    }

    private static String readLine(InputStream input) throws IOException{
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int prev = -1;
        int curr;
        
        while((curr = input.read()) != -1){
            if(prev == '\r' && curr == '\n'){
                byte[] bytes = buffer.toByteArray();
                //exluding the trailing \r
                return new String(bytes, 0, bytes.length - 1, StandardCharsets.US_ASCII); 
            }
            buffer.write(curr);
            prev = curr;
        }
        if(buffer.size() == 0){
            return null;
        }
        return buffer.toString(StandardCharsets.US_ASCII);
    }
}

