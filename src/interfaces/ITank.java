package interfaces;

import java.awt.geom.*;

public interface ITank extends IViewObject{
    void turnHead(double angle, boolean animate);
    void turnBody(double angle, boolean animate);
    Point2D.Double getHotSpot();
    double getAngleAtack();
}
