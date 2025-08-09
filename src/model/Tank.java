package model;

import consts.Consts;
import consts.ObjectType;
import consts.TankColour;
import interfaces.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import java.awt.geom.Point2D;
import java.time.LocalTime;

public class Tank extends GameObject {
    private LocalTime nextShot; // = LocalTime.now();

    protected TankColour colour;
    public TankColour getColour(){
        return colour;
    }

    public Tank(GameController host) {
        super(host);
        this.kind = ObjectType.tank;
    }

    @Override
    protected void initialize() {
        super.initialize();
        this.view = host.getTankView != null ? host.getTankView.get(colour) : null;
        this.view.setOnKeyEvent(( event, pressed) -> onKeyEvent(event, pressed));
        nextShot = LocalTime.now().plusSeconds(Consts.NextShotInterval);
    }

    @Override
    public boolean checkColision(GameObject obj) {
        if (kind == ObjectType.shot || kind == ObjectType.tank) {
            if (obj instanceof Shot)
                return this.getBounds().contains(obj.getBounds());
            else
                return super.checkColision(obj);
        }
        return false;
    }

    public Shot doShot(LocalTime time, int nextShotInterval) {
        if (time == null || time.isAfter(nextShot)) {
            Shot shot = new Shot(this);

            ITank tankView = (ITank)this.getView();
            Point2D hotSpot = tankView.getHotSpot();
            shot.play(Consts.ShotInitialRate, hotSpot.getX() - 3, hotSpot.getY() - 3);

            if (time != null)
                nextShot = time.plusSeconds(nextShotInterval);
            return shot;
        }
        return null;
    }

    private void onKeyEvent(KeyEvent event, boolean pressed) {
        KeyCode key = event.getCode();
        if (key == KeyCode.SPACE)
            doShot();
        else
        if (key == KeyCode.LEFT) {
            runDirection(0, pressed);
        }
        else
        if (key == KeyCode.RIGHT) {
            runDirection(180, pressed);
        }
        else
        if (key == KeyCode.UP) {
            runDirection(90, pressed);
        }
        else
        if (key == KeyCode.DOWN) {
            runDirection(270, pressed);
        }
    }

    private void runDirection(double angleTo, boolean play) {
        if (play && getActive()) {
            double angle = view.getAngle();
            if (!view.isRotation()) {
                if (Math.round(angle) != angleTo) {
                    getView().pause();
                    view.rotate(angleTo - angle, true);
                }
                else
                    getView().play(2.0);
            }
        }
        else getView().pause();
    }

    @Override
    public void play(double rate, double x, double y) {
        super.play(rate, x, y);
        //nextShot = LocalTime.now().plusSeconds(1);
    }

    public Shot doShot() {
        return doShot(LocalTime.now(), Consts.NextShotInterval);
    }

    public static class Brown extends Tank {
        public Brown(GameController host) {
            super(host);
        }

        @Override
        protected void initialize() {
            colour = TankColour.brown;
            super.initialize();
        }
    }

    public static class Green extends Tank {
        public Green(GameController host) {
            super(host);
        }

        @Override
        protected void initialize() {
            colour = TankColour.green;
            super.initialize();
        }
    }
}
