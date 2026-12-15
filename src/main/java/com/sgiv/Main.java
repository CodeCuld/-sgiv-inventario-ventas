package com.sgiv;
import com.sgiv.view.MainWindow;import javax.swing.*;
public class Main{
    public static void main(String[]args){
        SwingUtilities.invokeLater(()->{
            try{
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());
            }catch(Exception ignored){}
            new MainWindow().setVisible(true);
        });
    }
}
