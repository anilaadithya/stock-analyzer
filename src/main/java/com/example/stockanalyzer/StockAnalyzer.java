package com.example.stockanalyzer;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StockAnalyzer extends Application {

    private BorderPane root;
    private GridPane gridPane;
    private final Map<String, VBox> stockCards = new ConcurrentHashMap<>();
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Ethical AI Stock Analyzer");

        root = new BorderPane();
        root.setStyle("-fx-background-color: #1a202c;");

        root.setTop(createNavigationBar());
        root.setCenter(createHomePage());

        Scene scene = new Scene(root, 1280, 850);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createNavigationBar() {
        HBox navBar = new HBox(30);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(15, 25, 15, 25));
        navBar.setStyle("-fx-background-color: #2d3748;");

        Label logo = new Label("AI Stock Analyzer");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logo.setTextFill(Color.WHITE);

        Button homeButton = createNavButton("Home");
        homeButton.setOnAction(e -> root.setCenter(createHomePage()));

        Button trendingButton = createNavButton("Trending");
        trendingButton.setOnAction(e -> root.setCenter(createTrendingPage()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navBar.getChildren().addAll(logo, spacer, homeButton, trendingButton);
        return navBar;
    }

    private Button createNavButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        button.setTextFill(Color.WHITE);
        button.setStyle("-fx-background-color: transparent;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #4a5568; -fx-background-radius: 6;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: transparent;"));
        return button;
    }

    private Node createHomePage() {
        VBox homePage = new VBox(20);
        homePage.setAlignment(Pos.CENTER);
        homePage.setPadding(new Insets(50));

        Label title = new Label("Ethical AI Stock Analyzer");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 60));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Harness the power of artificial intelligence to analyze stock market sentiment, providing ethical and transparent investment insights.");
        subtitle.setFont(Font.font("Arial", 18));
        subtitle.setTextFill(Color.LIGHTGRAY);
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(800);
        subtitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox buttonBar = new HBox(20);
        buttonBar.setAlignment(Pos.CENTER);
        Button startButton = createStyledButton("Start Analyzing", "#3b82f6");
        startButton.setOnAction(e -> root.setCenter(createTrendingPage()));
        Button learnMoreButton = createStyledButton("Learn More", "#4a5568");
        learnMoreButton.setOnAction(e -> showAlert("Learn More", "This feature is coming soon!"));

        buttonBar.getChildren().addAll(startButton, learnMoreButton);
        homePage.getChildren().addAll(title, subtitle, buttonBar);
        return homePage;
    }

    private Node createTrendingPage() {
        BorderPane trendingLayout = new BorderPane();
        trendingLayout.setPadding(new Insets(20));

        VBox topSection = new VBox(20);
        topSection.setAlignment(Pos.CENTER);
        topSection.setPadding(new Insets(0, 0, 20, 0));

        Label titleLabel = new Label("Trending Stocks");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        titleLabel.setTextFill(Color.WHITE);

        Button refreshButton = createStyledButton("Refresh Data", "#3b82f6");
        refreshButton.setOnAction(e -> refreshStockData());

        topSection.getChildren().addAll(titleLabel, refreshButton);
        trendingLayout.setTop(topSection);

        gridPane = new GridPane();
        gridPane.setHgap(20);
        gridPane.setVgap(20);
        gridPane.setAlignment(Pos.TOP_CENTER);

        populateInitialStockCards();

        ScrollPane scrollPane = new ScrollPane(gridPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        trendingLayout.setCenter(scrollPane);

        return trendingLayout;
    }

    private void populateInitialStockCards() {
        gridPane.getChildren().clear();
        stockCards.clear();
        List<Stock> stocks = createSampleStocks(); // Use hardcoded data
        if (!stocks.isEmpty()) {
            int column = 0;
            int row = 0;
            for (Stock stock : stocks) {
                VBox card = createStockCard(stock);
                stockCards.put(stock.getTicker(), card);
                gridPane.add(card, column, row);
                column++;
                if (column == 4) {
                    column = 0;
                    row++;
                }
            }
        }
    }

    private void refreshStockData() {
        VBox loadingBox = new VBox(20, new ProgressIndicator(), new Label("Refreshing data..."));
        loadingBox.setAlignment(Pos.CENTER);
        ((Label)loadingBox.getChildren().get(1)).setTextFill(Color.WHITE);
        root.setCenter(loadingBox);

        Task<List<Stock>> refreshTask = new Task<>() {
            @Override
            protected List<Stock> call() throws Exception {
                // Simulate a network delay
                Thread.sleep(1500);
                return createSampleStocks(); // Return the same sample data
            }
        };

        refreshTask.setOnSucceeded(event -> {
            updateAllStockCards(refreshTask.getValue());
            root.setCenter(createTrendingPage());
            showAlert("Refresh Complete", "Stock data has been updated.");
        });

        refreshTask.setOnFailed(event -> {
            root.setCenter(createTrendingPage());
            showAlert("Error", "An unexpected error occurred.");
        });

        new Thread(refreshTask).start();
    }

    private void updateAllStockCards(List<Stock> stocks) {
        for(Stock stock : stocks) {
            VBox card = stockCards.get(stock.getTicker());
            if (card != null) {
                GridPane detailsGrid = (GridPane) card.getChildren().get(2);

                Label priceValue = (Label) detailsGrid.getChildren().get(1);
                priceValue.setText(String.format("$%.2f", stock.getPrice()));

                Label changeValue = (Label) detailsGrid.getChildren().get(3);
                changeValue.setText(String.format("%.2f", stock.getChange()));

                Label changePercentValue = (Label) detailsGrid.getChildren().get(5);
                changePercentValue.setText(String.format("%.2f%%", stock.getChangePercent()));

                boolean isPositive = stock.getChange() >= 0;
                priceValue.setTextFill(isPositive ? Color.web("#4ade80") : Color.web("#f87171"));
                changeValue.setTextFill(isPositive ? Color.web("#4ade80") : Color.web("#f87171"));
                changePercentValue.setTextFill(isPositive ? Color.web("#4ade80") : Color.web("#f87171"));
            }
        }
    }


    private VBox createStockCard(Stock stock) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #2d3748; -fx-background-radius: 12;");
        card.setPrefWidth(280);
        card.setMaxWidth(280);

        Label tickerLabel = new Label(stock.getTicker());
        tickerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        tickerLabel.setTextFill(Color.WHITE);
        Label companyLabel = new Label(stock.getCompanyName());
        companyLabel.setFont(Font.font("Arial", 12));
        companyLabel.setTextFill(Color.LIGHTGRAY);
        VBox nameBox = new VBox(tickerLabel, companyLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, nameBox, spacer);

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(10);
        detailsGrid.setVgap(8);
        detailsGrid.add(createDataLabel("Price:"), 0, 0);
        detailsGrid.add(createDataValue(String.format("$%.2f", stock.getPrice()), stock.getChange() >= 0), 1, 0);
        detailsGrid.add(createDataLabel("Change:"), 0, 1);
        detailsGrid.add(createDataValue(String.format("%.2f", stock.getChange()), stock.getChange() >= 0), 1, 1);
        detailsGrid.add(createDataLabel("Change %:"), 0, 2);
        detailsGrid.add(createDataValue(String.format("%.2f%%", stock.getChangePercent()), stock.getChange() >= 0), 1, 2);

        card.getChildren().addAll(header, new Separator(), detailsGrid);
        return card;
    }

    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 20;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );
        button.setOnMouseEntered(e -> button.setStyle(button.getStyle() + "-fx-brightness: -0.2;"));
        button.setOnMouseExited(e -> button.setStyle(button.getStyle().replace("-fx-brightness: -0.2;", "")));
        return button;
    }

    private Label createDataLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", 14));
        label.setTextFill(Color.LIGHTGRAY);
        return label;
    }

    private Label createDataValue(String text, boolean isPositive) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        label.setTextFill(isPositive ? Color.web("#4ade80") : Color.web("#f87171"));
        return label;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2d3748;");
        dialogPane.lookup(".content.label").setStyle("-fx-text-fill: white;");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }

    // NEW METHOD: Creates a hardcoded list of stocks for presentation
    private List<Stock> createSampleStocks() {
        List<Stock> stocks = new ArrayList<>();
        stocks.add(new Stock("AMZN", "Amazon.com", 185.22, 2.56, 1.40));
        stocks.add(new Stock("AAPL", "Apple Inc.", 171.48, -1.89, -1.09));
        stocks.add(new Stock("MSFT", "Microsoft Corporation", 427.56, 1.99, 0.47));
        stocks.add(new Stock("NVDA", "NVIDIA Corporation", 903.55, -13.51, -1.47));
        stocks.add(new Stock("NFLX", "Netflix Inc.", 610.11, 5.34, 0.88));
        stocks.add(new Stock("META", "Meta Platforms", 471.91, -2.15, -0.45));
        stocks.add(new Stock("GOOGL", "Google Alphabet", 177.93, 0.18, 0.10));
        stocks.add(new Stock("TSLA", "Tesla Inc.", 175.79, -1.98, -1.11));
        return stocks;
    }
}

class Stock {
    private final String ticker;
    private final String companyName;
    private double price;
    private double change;
    private double changePercent;

    // Constructor for hardcoded sample data
    public Stock(String ticker, String companyName, double price, double change, double changePercent) {
        this.ticker = ticker;
        this.companyName = companyName;
        this.price = price;
        this.change = change;
        this.changePercent = changePercent;
    }

    public String getTicker() { return ticker; }
    public String getCompanyName() { return companyName; }
    public double getPrice() { return price; }
    public double getChange() { return change; }
    public double getChangePercent() { return changePercent; }
}
