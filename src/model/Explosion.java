package model;

import consts.ObjectType;

public class Explosion extends GameObject {
    public Explosion(GameController host) {
        super(host);
        this.kind = ObjectType.explosion;
    }

    @Override
    protected void initialize() {
        super.initialize();
        this.view = host.getPlayImageView != null ? host.getPlayImageView.get("file:resources/fire.gif") : null;
    }

    @Override
    public void play(double rate, double x, double y) {
        getView().moveTo(x, y);
        getView().show();
    }
}
