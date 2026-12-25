import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Random;
import javax.imageio.ImageIO;

public class RiverSnakeTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        Path folder=Files.createTempDirectory("snake");
        Path best=folder.resolve("best.txt");
        RiverSnake game=new RiverSnake(new Random(7),best);
        game.setSize(RiverSnake.WIDTH,RiverSnake.HEIGHT);
        game.tick(); check(game.body.get(0).x()==12);
        game.getActionMap().get("SPACE").actionPerformed(null);
        game.turn(2);
        for (int i=0;i<6;i++) game.tick();
        check(game.score==10 && game.body.size()==7 && !game.body.contains(game.food));
        game.turn(3); game.turn(2); game.tick();
        check(game.direction==3);
        game.getActionMap().get("P").actionPerformed(null);
        var old=game.body.get(0); game.tick();
        check(game.body.get(0).equals(old));
        game.getActionMap().get("P").actionPerformed(null);
        for (int i=0;i<3;i++) game.tick();
        game.turn(2);
        for (int i=0;i<4;i++) game.tick();
        BufferedImage image=new BufferedImage(720,590,BufferedImage.TYPE_INT_RGB);
        var g=image.createGraphics(); game.paint(g); g.dispose();
        if (args.length>0) ImageIO.write(image,"png",Path.of(args[0]).toFile());
        for (int i=0;i<30;i++) game.tick();
        check(game.state==RiverSnake.State.LOST);
        game.getActionMap().get("R").actionPerformed(null);
        check(game.score==0 && game.best>=10 && game.state==RiverSnake.State.PLAYING);
        game.turn(3); game.tick(); game.turn(2); game.tick(); game.turn(1); game.tick();
        check(game.state==RiverSnake.State.LOST);
        check(new RiverSnake(new Random(),best).best==game.best);
        game.body.clear();
        for(int i=0;i<RiverSnake.COLS;i++) for(int j=0;j<RiverSnake.ROWS;j++) game.body.add(new RiverSnake.Cell(i,j));
        game.placeFood(); check(game.state==RiverSnake.State.WON);
        Files.delete(best); Files.delete(folder);
        System.out.println("River Snake checks passed");
    }
}
