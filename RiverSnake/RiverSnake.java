import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import java.io.IOException;

/** A pond, a hungry river snake and a succession of floating golden fruits. */
public class RiverSnake extends JPanel {
    static final int COLS=28, ROWS=18, CELL=24, X=24, Y=98;
    static final int WIDTH=720, HEIGHT=590;
    static final int[] DX={1,0,-1,0}, DY={0,1,0,-1};
    enum State { READY, PLAYING, PAUSED, LOST, WON }
    record Cell(int x,int y) {}
    final ArrayList<Cell> body=new ArrayList<>();
    final Random random;
    Cell food;
    int direction, pending, score, best;
    boolean turned;
    State state;
    final Path scoreFile;
    final Timer timer;
    boolean writable=true;

    RiverSnake(Random random, Path scoreFile) {
        this.random=random;
        this.scoreFile=scoreFile;
        setPreferredSize(new Dimension(WIDTH,HEIGHT));
        setBackground(new Color(0x071E2A));
        try {
            if (Files.isRegularFile(scoreFile)) best=Math.max(0,Integer.parseInt(Files.readString(scoreFile).strip()));
        } catch (IOException | NumberFormatException ignored) { best=0; }
        timer=new Timer(140,e -> { tick(); repaint(); });
        reset();
        String[] keys={"RIGHT","DOWN","LEFT","UP","D","S","A","W","SPACE","P","R"};
        for (int i=0;i<keys.length;i++) {
            int key=i;
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keys[i]),keys[i]);
            getActionMap().put(keys[i],new AbstractAction() {
                public void actionPerformed(ActionEvent event) {
                    if (key<8) turn(key%4);
                    else if (key==10) { reset(); state=State.PLAYING; }
                    else if (state==State.PLAYING) state=State.PAUSED;
                    else if (state==State.PAUSED || state==State.READY) state=State.PLAYING;
                    else { reset(); state=State.PLAYING; }
                    repaint();
                }
            });
        }
    }
    void reset() {
        body.clear();
        for (int x=12;x>=7;x--) body.add(new Cell(x,9));
        food=new Cell(18,9);
        state=State.READY;
        score=direction=pending=0;
        turned=false;
        timer.setDelay(140);
    }
    void turn(int next) {
        if (state!=State.PLAYING || turned || next==direction || next==(direction+2)%4) return;
        pending=next; turned=true;
    }
    void placeFood() {
        int free=COLS*ROWS-body.size();
        if (free==0) { state=State.WON; food=null; return; }
        int pick=random.nextInt(free);
        for (int y=0;y<ROWS;y++) for (int x=0;x<COLS;x++) {
            Cell c=new Cell(x,y);
            if (!body.contains(c) && pick--==0) { food=c; return; }
        }
    }
    void tick() {
        if (state!=State.PLAYING) return;
        direction=pending;
        turned=false;
        Cell head=body.get(0);
        Cell next=new Cell(head.x+DX[direction],head.y+DY[direction]);
        boolean eating=next.equals(food);
        // The tail leaves its cell on a normal move.
        int occupied=body.size()-(eating?0:1);
        if (next.x<0 || next.x>=COLS || next.y<0 || next.y>=ROWS ||
                body.subList(0,occupied).contains(next)) {
            state=State.LOST; return;
        }
        if (!eating) body.remove(body.size()-1);
        body.add(0,next);
        if (eating) {
            score+=10;
            if (score>best) {
                best=score;
                try { Files.writeString(scoreFile,Integer.toString(best)); writable=true; }
                catch (IOException ex) { writable=false; }
            }
            timer.setDelay(Math.max(65,140-(score/40)*9));
            placeFood();
        }
    }
    void label(Graphics2D g,String text,int x,int y,int size,int rgb,boolean center) {
        g.setFont(new Font("SansSerif",Font.BOLD,size));
        g.setColor(new Color(rgb));
        if (center) x-=g.getFontMetrics().stringWidth(text)/2;
        g.drawString(text,x,y);
    }
    void fruit(Graphics2D g,Cell f) {
        int x=X+f.x*CELL+12, y=Y+f.y*CELL+12;
        g.setPaint(new RadialGradientPaint(x,y,24,new float[]{0f,1f},new Color[]{new Color(255,200,88,105),new Color(255,200,88,0)}));
        g.fillOval(x-24,y-24,48,48);
        g.setColor(new Color(0xFFB436)); g.fillOval(x-9,y-8,18,18);
        g.setColor(new Color(0xFFE49D)); g.fillOval(x-5,y-4,6,5);
        g.setColor(new Color(0x86E395)); g.fillOval(x+1,y-12,8,5);
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g=(Graphics2D)graphics.create();
        double scale=Math.min(getWidth()/(double)WIDTH,getHeight()/(double)HEIGHT);
        g.translate((getWidth()-WIDTH*scale)/2,(getHeight()-HEIGHT*scale)/2);
        g.scale(scale,scale);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        label(g,"River Snake",24,48,29,0xE2FEF6,false);
        label(g,"Collect the fruit. Stay in the water.",25,75,14,0x9ABFC2,false);
        label(g,"SCORE",492,39,12,0x98C9CD,true);
        label(g,"BEST",576,39,12,0x98C9CD,true);
        label(g,"LEVEL",658,39,12,0x98C9CD,true);
        label(g,""+score,492,68,23,0xAFF09B,true);
        label(g,""+best,576,68,23,0xFFCF7A,true);
        label(g,""+(1+Math.min(9,score/40)),658,68,23,0xE2FEF6,true);
        g.setPaint(new GradientPaint(0,Y,new Color(0x145465),0,530,new Color(0x0D364B)));
        g.fillRoundRect(X,Y,COLS*CELL,ROWS*CELL,17,17);
        for (int j=0;j<ROWS;j++) for (int i=0;i<COLS;i++) {
            int x=X+i*CELL,y=Y+j*CELL;
            g.setColor(new Color(179,255,238,28)); g.fillOval(x+11,y+11,2,2);
            if ((i*47+j*31)%19==0) {
                g.setColor(new Color(100,210,222,55)); g.drawArc(x+4,y+6,15,7,190,155); g.drawLine(x+6,y+16,x+13,y+16);
            }
        }
        if (food!=null) fruit(g,food);
        for (int i=body.size()-1;i>=0;i--) {
            Cell c=body.get(i);
            int x=X+c.x*CELL, y=Y+c.y*CELL;
            g.setColor(new Color(4,31,41,100)); g.fillRoundRect(x+2,y+5,21,21,9,9);
            g.setColor(new Color(i==0 ? 0xD8FA79 : i%2==0 ? 0x5DE5A7 : 0x7DEEB1));
            g.fillRoundRect(x+1,y+1,22,22,10,10);
            if (i==0) {
                g.setColor(new Color(0x163E44));
                for (int side:new int[]{-5,5}) g.fillOval(x+10+4*DX[direction]+side*DY[direction],
                    y+10+4*DY[direction]+side*DX[direction],5,5);
            }
        }
        if (state!=State.PLAYING) {
            String title=state==State.READY?"Ready to swim?":state==State.PAUSED?"Paused":state==State.WON?"Pond cleared!":"Game over";
            g.setColor(new Color(4,24,33,235));
            g.fillRoundRect(185,184,350,104,24,24);
            label(g,title,360,228,27,0xE2FEF6,true);
            label(g,state==State.READY?"Press Space to start":state==State.PAUSED?"Space to resume":"Press R to play again",
                360,260,16,0xF9CA75,true);
        }
        label(g,"Arrow keys or WASD to steer     /     Space to pause     /     R to restart",360,561,14,0xB5DADD,true);
        if (!writable) label(g,"Best score is for this session only",360,582,12,0xFFCF7A,true);
        g.dispose();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame=new JFrame("River Snake");
            RiverSnake game=new RiverSnake(new Random(),Path.of(System.getProperty("user.home"),".river-snake-best"));
            frame.setContentPane(game);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack(); frame.setLocationRelativeTo(null);
            frame.addWindowFocusListener(new WindowAdapter() {
                public void windowLostFocus(WindowEvent e) {
                    if (game.state==State.PLAYING) { game.state=State.PAUSED; game.repaint(); }
                }
            });
            frame.setVisible(true); game.timer.start();
        });
    }
}
