import javax.swing.*;
/**
 * Write a description of class jframe here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class jframe
{
    public static void main(String args[])
    {
        JFrame.setDefaultLookAndFeelDecorated(true);
        JFrame frame = new JFrame("Welcome to JButtons");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300,200);

        JPanel panel = new JPanel();

        JButton b1 = new JButton("Click 1");
        JButton b2 = new JButton("Click 2");

        panel.add(b1);
        panel.add(b2);

        frame.add(panel);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
