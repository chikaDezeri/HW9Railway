package com.heroku.java;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@RestController
public class DbInputController {

    private final DataSource dataSource;

    @Autowired
    public DbInputController(DataSource dataSource) {
        this.dataSource = dataSource;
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
}
