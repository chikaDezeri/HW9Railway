package com.heroku.java;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.sql.Statement;
import javax.sql.DataSource;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

@SpringBootApplication
@RestController
public class GettingStartedApplication {
    private final DataSource dataSource;

    @Autowired
    public GettingStartedApplication(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/database")
    String database(Map<String, Object> model) {
        try (Connection connection = dataSource.getConnection()) {
            final var statement = connection.createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string (tick timestamp, random_string varchar(50))");
            statement.executeUpdate("INSERT INTO table_timestamp_and_random_string VALUES (now(), '" + getRandomString() + "')");

            final var resultSet = statement.executeQuery("SELECT tick, random_string FROM table_timestamp_and_random_string");
            final var output = new ArrayList<>();
            while (resultSet.next()) {
                output.add("Read from DB: " + resultSet.getTimestamp("tick") + " - " + resultSet.getString("random_string"));
            }

            model.put("records", output);
            return "database";

        } catch (Throwable t) {
            model.put("message", t.getMessage());
            return "error";
        }
    }

    @GetMapping("/dbinput")
    public String dbInputForm() {
        return """
            <html>
            <head>
                <title>DB Input</title>
            </head>
            <body>
                <h1>Add a String to the Database</h1>
                <form method="POST" action="/dbinput">
                    <input type="text" name="userInput" maxlength="50" required />
                    <button type="submit">Submit</button>
                </form>
            </body>
            </html>
        """;
    }

    @PostMapping("/dbinput")
    public String handleDbInput(@RequestParam String userInput) {

        try (Connection connection = dataSource.getConnection()) {
            Statement statement = connection.createStatement();

            statement.executeUpdate(
                "INSERT INTO table_timestamp_and_random_string VALUES (now(), '" 
                + userInput + "')"
            );

        } catch (Exception e) {
            return "<html><body>Error: " + e.getMessage() + "</body></html>";
        }

        return """
            <html>
            <body>
                <p>Saved!</p>
                <a href="/database">View Database</a><br>
                <a href="/dbinput">Add Another</a>
            </body>
            </html>
        """;
    }
    private String getRandomString() {
        String chars = "abcdefghijklmnopqrstuvwxyz";
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        System.out.println("Print statement inside the GettingStartedApplication.database() method, Chika David Ezeri");
        return sb.toString();
    }

    public static void main(String[] args) {
        SpringApplication.run(GettingStartedApplication.class, args);
    }
}
