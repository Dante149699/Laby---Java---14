package ru.guu;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class App extends Application {
    private Circle circle;
    private AnimationTimer timer;
    private Label state;
    private Button pauseButton;
    private double t=0;
    private long last=0;
    private boolean playing=false;
    private final double cx=300, cy=210, maxRadius=145, turns=3;

    @Override public void start(Stage stage) {
        circle=new Circle(15, Color.CORAL);
        circle.getStyleClass().add("circle");
        Button startButton=new Button("Запустить заново");
        pauseButton=new Button("Пауза");
        pauseButton.setDisable(true);
        state=new Label("Состояние: Ожидание");

        startButton.setOnAction(e -> startAnimation());
        pauseButton.setOnAction(e -> pauseResume());

        Pane field=new Pane(circle);
        field.setPrefSize(600,420);
        field.setMinSize(600,420);
        VBox controls=new VBox(10,startButton,pauseButton,state,field);
        controls.setAlignment(Pos.CENTER);
        controls.getStyleClass().add("root");
        Scene scene=new Scene(controls,640,520);
        scene.getStylesheets().add(getClass().getResource("/ru/guu/styles.css").toExternalForm());

        timer=new AnimationTimer() {
            @Override public void handle(long now) {
                if(last==0) { last=now; return; }
                t+=(now-last)/1_000_000_000.0/8.0;
                last=now;
                if(t>=1) {
                    t=1; updatePosition(); stop();
                    playing=false; state.setText("Состояние: Завершено");
                    pauseButton.setDisable(true);
                } else updatePosition();
            }
        };

        stage.setTitle("ЛЗ14 — Анимация и стилизация");
        stage.setScene(scene); stage.show();
    }

    private void startAnimation() {
        timer.stop(); t=0; last=0; updatePosition();
        playing=true; state.setText("Состояние: Выполняется");
        pauseButton.setText("Пауза"); pauseButton.setDisable(false);
        timer.start();
    }

    private void pauseResume() {
        if(playing) {
            timer.stop(); playing=false;
            state.setText("Состояние: Пауза"); pauseButton.setText("Продолжить");
        } else {
            playing=true; last=0;
            state.setText("Состояние: Выполняется"); pauseButton.setText("Пауза");
            timer.start();
        }
    }

    private void updatePosition() {
        double r=10+maxRadius*t;
        double angle=2*Math.PI*turns*t;
        circle.setCenterX(cx+r*Math.cos(angle));
        circle.setCenterY(cy+r*Math.sin(angle));
    }

    public static void main(String[] args) { launch(args); }
}
