package com.rishirajdhr.weavefw;

import java.io.IOException;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.util.Scanner;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;

public class Main {
  public static void main(String[] args){
    InetSocketAddress address = new InetSocketAddress("localhost", 3060);
    HttpServer server;
    try {
      server = HttpServer.create(address, 0);
      System.out.println("Http server created");
    } catch (BindException be) {
      System.err.println("Could not bind server to port 3060");
      throw new RuntimeException(be);
    } catch (IOException ioe) {
      System.err.println("Some I/O error occurred");
      throw new RuntimeException(ioe);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    server.createContext(
        "/",
        (exchange -> {
          System.out.println("Received request");
          System.out.println("Method: " + exchange.getRequestMethod());
          Headers responseHeaders = exchange.getResponseHeaders();
          responseHeaders.add("Content-Type", "text/plain");
          responseHeaders.add("My-random-header", "yoyoyo");
          String message = "Hello, World!\n";
          exchange.sendResponseHeaders(200, message.getBytes().length);
          OutputStream responseBodyStream = exchange.getResponseBody();
          responseBodyStream.write(message.getBytes());
          responseBodyStream.close();
        }));
    server.start();
    Scanner scanner = new Scanner(System.in);
    while (true) {
      System.out.print("Type 'exit' to stop the server: ");
      String cmd = scanner.nextLine();
      if (cmd.equalsIgnoreCase("exit")) {
        server.stop(0);
        break;
      }
    }
  }
}
