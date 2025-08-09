package model;

import consts.Consts;
import consts.ObjectType;
import consts.TankColour;
import interfaces.Consumers;
import interfaces.Functions;
import interfaces.ITank;
import interfaces.IViewObject;

import java.awt.geom.*;
import java.time.LocalTime;
import java.util.*;
import javafx.application.Platform;

public class GameController implements Observer {
    private Timer timer;
    private ArrayList<Tank> tanks;
    private ArrayList<Shot> shots;
    private ArrayDeque<Tank> enemyTanks;
    private ArrayDeque<GameObject> removeQueue;

    private LocalTime enemyNextStart;
    private Random rand1 = new Random(0);
    private Random rand2 = new Random(0);
    private Tank selTank;
    private int gameOverState;

    public Functions.F2<ITank, TankColour> getTankView = null;
    public Functions.F1<IViewObject> getShotView = null;
    public Functions.F2<IViewObject, String> getPlayImageView = null;
    public Consumers.C1<Boolean> onGameOver = null;

    // region Bounds property
    private Rectangle2D bounds = new Rectangle2D.Double();
    public void setBounds(double left, double top, double width, double height){
        bounds.setRect(left, top, width, height);
    }
    // endregion

    public GameController(){
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> timerTick());
            }
        }, 0, 100);
        tanks = new ArrayList<>();
        shots = new ArrayList<>();
        removeQueue = new ArrayDeque<>();
    }

    private void timerTick(){
        if (gameOverState >= 3) return;

        if (gameOverState == 0) {
            if (enemyTanks != null && enemyTanks.size() > 0)
                launchEnemyTanks();

            if (selTank == null) {
                selTank = new Tank.Green(this);
                tanks.add(selTank);
                selTank.getView().moveTo((bounds.getWidth() - 40) / 2, bounds.getHeight() - 50);
                selTank.getView().show();
                selTank.getView().setSelected(true);
            }

            launchShots();
        }
        removeQueueObjects();
        checkWin();

        if (gameOverState >= 1)
            finish();
    }

    private void finish() {
         if (tanks.isEmpty() && removeQueue.isEmpty() && shots.isEmpty()) {
             if (onGameOver != null) onGameOver.accept(gameOverState == 2);
                gameOverState = 3;
        }
    }

    private void launchEnemyTanks() {
        LocalTime now = LocalTime.now();
        if (now.isAfter(enemyNextStart)) {
            int offset = 10;
            int cw = 40;

            int channels = (int) ((bounds.getWidth() - offset * 2) / cw);
            int chanel = rand1.nextInt(10000) % (channels);
            int ch = chanel;

            Rectangle2D rect = new Rectangle2D.Double();
            while (true) {
                rect.setRect(offset + ch * cw, 0, cw, bounds.getHeight());
                if (!tanks.stream().anyMatch(tank -> tank.colour == TankColour.brown && tank.getBounds().intersects(rect))) {
                    Tank tank = enemyTanks.poll();
                    if (tank != null) {
                        tanks.add(tank);
                        tank.getView().rotate(180, false);
                        tank.play(Consts.TankInitialRate + (double) rand2.nextInt(7) / 10, rect.getX(), -50);
                    }
                    break;
                }
                ch = (ch >= channels-1) ? 0 : (ch + 1);
                if (ch == chanel)
                    break;
            }
            enemyNextStart = now.plusSeconds(Consts.EnemyTankNextStartInterval);
        }
    }

    public void launchShots() {
        if (tanks.size() > 0) {
            LocalTime now = LocalTime.now();

            for (Tank tank : tanks) {
                if (tank.getActive() && tank.getColour() == TankColour.brown) {
                    Shot shot = tank.doShot(now, 5);
                    if (shot != null) {
                        shots.add(shot);
                    }
                }
            }
        }
    }

    private void checkWin() {
        if (gameOverState < 2) {
            if (enemyTanks.isEmpty() && tanks.size() == 1 && tanks.get(0).getColour() == TankColour.green)
                gameOver(2);
        }
    }

    private void gameOver(int state) {
        gameOverState = state;
        LocalTime time = LocalTime.now().plusSeconds(2);
        while(tanks.size() > 0)
            removeLater(tanks.get(0), time, true);

        while(shots.size() > 0)
            removeItem(shots.get(0));
    }

    public void removeQueueObjects() {
        LocalTime now = LocalTime.now();
        GameObject obj;

        int n = removeQueue.size();
        while (n-- > 0) {
            obj = removeQueue.poll();
            if (obj.getLifeTime() != null && now.isAfter(obj.getLifeTime()))
                removeItem(obj);
            else
                removeQueue.add(obj);
        }
    }

    private <T> T findFirst(ArrayList<T> items, Functions.F2<Boolean, T> predicate) {
        for (T item: items) {
            if (predicate.get(item))
                return item;
        }
        return null;
    }

    private <T extends GameObject> void removeItem(T item) {
        if (item instanceof Tank) {
            item.stop();
            tanks.remove(item);
        }
        else
        if (item instanceof Shot) {
            item.stop();
            shots.remove(item);
        }
        else
            item.stop();
    }

    private <T extends GameObject> void removeLater(T item, LocalTime time, boolean setPause) {
        if (time == null) {
            removeItem(item);
            return;
        }

        item.setLifeTime(time);
        removeQueue.add(item);
        if (setPause)
            item.pause();

        if (item instanceof Tank) tanks.remove(item);
        else
            if (item instanceof Shot) shots.remove(item);
    }

    @Override
    public void update(Observable o, Object arg) {
        GameObject obj = (GameObject)o;
        if (obj == null) return;

        if (arg == GameAction.IsOutsided) {
            if (obj.kind == ObjectType.tank && ((Tank)obj).getColour() == TankColour.brown)
                gameOver(1);
            else
                removeItem(obj);
        }
        else
        if (arg == GameAction.LocationChanged) {
            Tank found = findFirst(tanks, t -> t != obj && t.getActive() && t.checkColision(obj));
            if (found != null) {
                //playExplosion( found.getBounds().createIntersection(obj.getBounds()) );
                playExplosion( found.getBounds() );
                LocalTime time = LocalTime.now().plusSeconds(1);
                removeLater(found, time, true);
                removeLater(obj, obj instanceof Shot ? null : time, true);
                if (selTank == found || selTank == obj)
                    gameOver(1);
            }
        }
    }

    private void playExplosion(Rectangle2D pos) {
        Explosion exp = new Explosion(this);
        exp.play(0, pos.getCenterX() - 30, pos.getCenterY() - 60);
        removeLater(exp, LocalTime.now().plusSeconds(1), false);
    }

    public void startGame(){
        if (getTankView == null) return;

        gameOverState = 0;
        selTank = null;
        enemyNextStart = LocalTime.now();
        enemyTanks = new ArrayDeque<>();
        for (int i = 0; i < Consts.EnemyTanksCount; i++)
            enemyTanks.add(new Tank.Brown(this));
    }
}
