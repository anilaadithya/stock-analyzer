module com.example.stockanalyzer {
    // We need this module for the JavaFX UI components.
    requires javafx.controls;

    // This "opens" our package to the JavaFX modules
    // so they can access our application code to launch the window
    // and display the data in the table.
    opens com.example.stockanalyzer to javafx.graphics, javafx.base;
}

