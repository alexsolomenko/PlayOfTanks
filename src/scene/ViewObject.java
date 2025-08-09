package scene;

import interfaces.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.scene.input.KeyEvent;
//import java.awt.event.KeyEvent;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.awt.*;
import java.awt.geom.*;

public class ViewObject extends Pane implements IViewObject {
    protected Pane parent;

    public Consumers.C4<Double, Double, Double, Double> onLayoutChanged;
    public Consumers.C2<KeyEvent, Boolean> onKeyEvent;
    public Consumers.C0 onOutside;

    private double frac = 1;
    private boolean checkOutside;
    private Point2D startPos;
    private double distance;
    private Transition transition;
    private RotateTransition rotation;

    public ViewObject(Pane parent){
        this.parent = parent;
        this.checkOutside = false;
        transition = new Transition() {
            {
                setCycleDuration(Duration.INDEFINITE);
            }

            @Override
            protected void interpolate(double f) {
                translate();
            }
        };
        transition.setCycleCount(Timeline.INDEFINITE);
        transition.setAutoReverse(true);

        setOnKeyPressed(event -> {
            if (onKeyEvent != null)
                onKeyEvent.accept(event, true);
        });
        setOnKeyReleased(event -> {
            if (onKeyEvent != null)
                onKeyEvent.accept(event, false);
        });

        //this.setBorder(new Border(new BorderStroke(Color.RED, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(1)) ) );
    }

    private void translate(){
        distance += frac;
        double angle = getAngle();
        double x = startPos.getX() - distance * Math.cos(Math.toRadians(angle));
        double y = startPos.getY() - distance * Math.sin(Math.toRadians(angle));

        if (Math.round(x * 100) != 0)
            setLayoutX(x);
        if (Math.round(y * 100) != 0)
            setLayoutY(y);
    }

    @Override
    public void resize(double width, double height) {
        super.resize(width, height);

        double x = this.getLayoutX();
        double y = this.getLayoutY();
        if (onLayoutChanged != null)
            onLayoutChanged.accept(x, y, width, height);

        if (parent != null && parent.getLayoutBounds().intersects(x, y, width, height))
            checkOutside = true;
        else {
            if (checkOutside) {
                dispose();
                if (onOutside != null) {
                    Platform.runLater(() -> onOutside.accept());
                }
            }
        }
    }

    //region IViewObject interface
    @Override
    public void moveTo(double x, double y) {
        setLayoutX(x);
        setLayoutY(y);
    }

    @Override
    public void play(double fraction) {
        if (transition != null && transition.getStatus() != Animation.Status.RUNNING) {
            this.frac = fraction;
            this.startPos = new Point.Double(getLayoutX(), getLayoutY());
            this.distance = 0;
            this.checkOutside = false;
            if (transition != null)
                transition.play();
        }
    }

    @Override
    public void pause() {
        if (transition != null)
            transition.pause();
    }

    @Override
    public void show() {
        checkOutside = false;
        if (this.parent != null)
            this.parent.getChildren().add(this);
    }

    @Override
    public void hide() {
        if (transition != null)
            transition.stop();
        if (this.parent != null)
            this.parent.getChildren().remove(this);
    }

    @Override
    public void rotate(double angle, boolean animate) {
        if (animate){
            rotation = new RotateTransition(Duration.millis(200), this);
            rotation.setByAngle(angle);
            rotation.setCycleCount(1);
            rotation.setAutoReverse(false);
            rotation.play();
        }
        else
            setRotate(angle);
    }

    @Override
    public double getAngle() {
        return this.getRotate();
    }

    @Override
    public void dispose() {
        this.setFocusTraversable(false);
        if (this.transition != null)
            this.transition.stop();
        this.transition = null;
        if (this.parent != null)
            this.parent.getChildren().remove(this);
        this.parent = null;
    }

    @Override
    public void setOnLayoutChanged(Consumers.C4<Double, Double, Double, Double> handler) {
        onLayoutChanged = handler;
    }

    @Override
    public void setOnKeyEvent(Consumers.C2<KeyEvent, Boolean> handler) {
        this.onKeyEvent = handler;
    }

    @Override
    public void setOnOutside(Consumers.C0 handler) {
        onOutside = handler;
    }

    @Override
    public void setSelected(boolean state) {
        this.setFocusTraversable(state);
        this.setFocused(state);
        this.requestFocus();
    }

    @Override
    public boolean isRotation() {
        return rotation != null && rotation.getStatus() == Animation.Status.RUNNING;
    }

    @Override
    public boolean isMoving() {
        return transition != null && transition.getStatus() == Animation.Status.RUNNING;
    }
    //endregion
}
