package model;

import consts.ObjectType;
import interfaces.IViewObject;
import java.awt.*;
import java.awt.geom.*;
import java.time.LocalTime;
import java.util.Observable;

public class GameObject extends Observable{
    protected IViewObject view;
    public IViewObject getView() { return this.view; }

    private LocalTime lifeTime;
    public LocalTime getLifeTime() {
        return lifeTime;
    }
    public void setLifeTime (LocalTime value) {
        lifeTime = value;
    }

    private boolean active = false;
    public boolean getActive(){
        return active;
    }

    protected ObjectType kind = ObjectType.unknown;
    public ObjectType getKind(){
        return kind;
    }

    private Rectangle2D bounds = new Rectangle.Double();
    public Rectangle2D getBounds(){
        return bounds;
    }

    protected GameController host;
    public GameController getHost(){
        return host;
    }

    protected void initialize() { }

    public GameObject(GameController host){
        this.host = host;
        this.addObserver(host);
        initialize();
        this.view.setOnLayoutChanged((left, top, width, height) -> {
            bounds.setRect(left, top, width, height);
            this.setChanged();
            this.notifyObservers(GameAction.LocationChanged);
            active = true;
        });
        this.view.setOnOutside(() -> {
            this.setChanged();
            this.notifyObservers(GameAction.IsOutsided);
            active = false;
        });
    }

    public boolean checkColision(GameObject obj) {
        return this.getBounds().intersects(obj.getBounds());
    }

    public void play(double rate, double x, double y) {
        getView().moveTo(x, y);
        getView().show();
        getView().play(rate);
        active = true;
    }

    public void pause() {
        getView().pause();
        active = false;
    }

    public void stop() {
        getView().dispose();
        active = false;
    }
}

