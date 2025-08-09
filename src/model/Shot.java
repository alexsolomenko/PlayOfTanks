package model;

import consts.ObjectType;
import interfaces.ITank;

import java.time.LocalTime;

public class Shot extends GameObject {
    private Tank owner;

    public Shot(Tank tank) {
        super(tank.getHost());
        this.owner = tank;
        this.kind = ObjectType.shot;
    }

    @Override
    protected void initialize() {
        super.initialize();
        this.view = host.getShotView != null ? host.getShotView.get() : null;
    }

    @Override
    public void setLifeTime(LocalTime value) {
        super.setLifeTime(null);
    }

    @Override
    public void play(double rate, double x, double y) {
        super.play(rate, x, y);
        ITank tankView = (ITank)owner.getView();
        if (tankView != null)
            getView().rotate(tankView.getAngleAtack(), false);
    }
}
