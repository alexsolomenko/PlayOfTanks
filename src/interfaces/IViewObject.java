package interfaces;

//import java.awt.event.KeyEvent;
import javafx.scene.input.KeyEvent;

public interface IViewObject{
    void moveTo(double x, double y);
    void play(double fraction);
    void pause();
    void show();
    void hide();
    void rotate(double angle, boolean animate);
    void dispose();
    double getAngle();
    void setOnLayoutChanged(Consumers.C4<Double, Double, Double, Double> handler);
    void setOnKeyEvent(Consumers.C2<KeyEvent, Boolean> handler);
    void setOnOutside(Consumers.C0 handler);
    void setSelected(boolean state);
    boolean isRotation();
    boolean isMoving();
}
