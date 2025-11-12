package com.example.shenkel_project2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class gameScreen extends AppCompatActivity{
    //declaring all my variables below
    private GridLayout gameGrid;
    private TextView minesLeftText;
    private TextView gameStatusText;
    private int numRows;
    private int numCols;
    private int perMines;
    private int numMines;
    private Button[][] buttons;
    private boolean[][] isMine;
    private boolean[][] isRevealed;
    private boolean[][] isFlag;
    private int minesLeft;
    private boolean gameOver;
    private String uncColor;
    private String covColor;
    private String susColor;
    private String mineColor;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.secondWindow), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //init variables
        gameGrid=findViewById(R.id.gameGrid);
        minesLeftText=findViewById(R.id.minesLeftText);
        gameStatusText=findViewById(R.id.gameStatusText);

        Intent getVals=getIntent();
        numRows = getVals.getIntExtra("numRows", 0);
        numCols=getVals.getIntExtra("numCols", 0);
        perMines=getVals.getIntExtra("percentMines",0);
        uncColor= getVals.getStringExtra("uncColor");
        covColor=getVals.getStringExtra("covColor");
        susColor=getVals.getStringExtra("susColor");
        mineColor=getVals.getStringExtra("mineColor");

        buttons= new Button[numRows][numCols];
        isMine=new boolean[numRows][numCols];
        isRevealed=new boolean[numRows][numCols];
        isFlag=new boolean[numRows][numCols];

        //logic to calc num if mines
        numMines=(numRows*numCols*perMines)/100;
        minesLeft=numMines;

        minesLeftText.setText("Mines Left: "+minesLeft);
        gameStatusText.setText("Playing");

        gameGrid.setRowCount(numCols);//kinda had to hard code it bc it would swap the rows and columns
        gameGrid.setColumnCount(numRows);


        for(int i=0;i<numRows;i++){//logic to create the grid for the game
            for(int j=0;j<numCols;j++){
                buttons[i][j]=new Button(this);
                int row=i;
                int col=j;
                buttons[i][j].setOnClickListener(v ->{
                    handleClick(row,col);
                });
                //flag w long press button logic will go here
                buttons[i][j].setOnLongClickListener(v -> {
                    if(gameOver) return true;

                    if(!isRevealed[row][col]){
                        if(!isFlag[row][col]){//placing flag
                            buttons[row][col].setText("flag");
                            isFlag[row][col]=true;
                            minesLeft--;
                            buttons[row][col].setBackgroundColor(getColorFromName(susColor));
                        }else{//remove flag
                            buttons[row][col].setText("");
                            isFlag[row][col]=false;
                            minesLeft++;
                            buttons[row][col].setBackgroundColor(getColorFromName(covColor));
                        }
                        gameStatusText.setText("Playing");
                        minesLeftText.setText("Mines left: "+minesLeft);
                    }
                    return true;
                });

                GridLayout.LayoutParams param=new GridLayout.LayoutParams();
                param.width=0;
                param.height=0;
                param.rowSpec = GridLayout.spec(j, 1f);
                param.columnSpec = GridLayout.spec(i, 1f);
                buttons[i][j].setLayoutParams(param);
                gameGrid.addView(buttons[i][j]);
                buttons[i][j].setBackgroundColor(getColorFromName(covColor));
            }
        }

        //logic to place the mines at random in our game grid
        while(numMines>0){
            int i=(int)(Math.random()*numRows);
            int j=(int)(Math.random()*numCols);
            if(!isMine[i][j]){
                isMine[i][j]=true;
                numMines--;
            }
        }
    }
    private void handleClick(int row, int col){//handles the logic of holding down on to any of the buttons on the grid
        if (gameOver) return;//if game is over we ignore this
        if(isRevealed[row][col]) return;
        if (isFlag[row][col]) return;
        isRevealed[row][col]=true;

        if(isMine[row][col]){//here we see if they lose
            gameStatusText.setText("Game Over");
            Toast.makeText(this, "Game Over!", Toast.LENGTH_SHORT).show();
            gameOver=true;
            for(int i=0;i<numRows;i++){
                for(int j=0;j<numCols;j++){
                    if(isMine[i][j]) {
                        buttons[i][j].setText("X");
                        buttons[i][j].setBackgroundColor(getColorFromName(mineColor));
                    }
                }
            }
            return;
        }else{//count mines surrounding the button
            int mineCounter=0;
            //for loop logic which will increase the mine counter each time
            for (int i = row - 1; i <= row + 1; i++){
                for (int j = col - 1; j <= col + 1; j++){
                    if (i == row && j == col) continue;
                    if (i >= 0 && i < numRows && j >= 0 && j < numCols) {
                        if (isMine[i][j]) mineCounter++;
                    }
                }
            }
            if(mineCounter==0){//reveal neighhbors
                buttons[row][col].setText("");
                buttons[row][col].setBackgroundColor(getColorFromName(uncColor));
                revealNeigh(row,col);
            }else {
                buttons[row][col].setText(String.valueOf(mineCounter));
                buttons[row][col].setBackgroundColor(getColorFromName(uncColor));
            }
        }

        //checking for win
        int revealedSafeCells = 0;
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numCols; j++) {
                if (isRevealed[i][j] && !isMine[i][j]) {
                    revealedSafeCells++;
                }
            }
        }
        int totalSafeCells = (numRows * numCols) - numMines;
        if (revealedSafeCells == totalSafeCells) {
            gameStatusText.setText("You Won!");
            Toast.makeText(this, "You Won!", Toast.LENGTH_SHORT).show();
            gameOver = true;
        }
    }//end of handleClick

    //method for color selection on grid
    private int getColorFromName(String colorSelection) {
        switch (colorSelection.toLowerCase()) {
            case "red": return android.graphics.Color.RED;
            case "green": return android.graphics.Color.GREEN;
            case "yellow": return android.graphics.Color.YELLOW;
            case "purple": return android.graphics.Color.MAGENTA;
            case "orange": return android.graphics.Color.rgb(255, 165, 0);
            default: return android.graphics.Color.LTGRAY;
        }
    }

    private void revealNeigh(int row, int col){
        for (int i = row - 1; i <= row + 1; i++){
            for (int j = col - 1; j <= col + 1; j++){
                //skip  current cell
                if (i == row && j == col) continue;
                //check that we inside the grid
                if (i >= 0 && i < numRows && j >= 0 && j < numCols) {
                    if (!isRevealed[i][j] && !isMine[i][j]) {
                        handleClick(i, j);
                    }
                }
            }
        }
    }



}//end of gameclass (note to self)


