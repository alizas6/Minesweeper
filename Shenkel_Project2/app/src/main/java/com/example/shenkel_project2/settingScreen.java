package com.example.shenkel_project2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;

public class settingScreen extends AppCompatActivity {
    private Spinner numRowsSpinner;
    private Spinner numColsSpinner;
    private Spinner percentMinesSpinner;
    private Spinner uncColorSpinner;
    private Spinner covColorSpinner;
    private Spinner susColorSpinner;
    private Spinner mineColorSpinner;

    //helped function i took from youtube to help each spinner be set up correctly
    private void setupSpinner(Spinner spinner,int arrayResId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,arrayResId,android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_setting_screen);

        //initializing all spinners w their id inputs
        numRowsSpinner=findViewById(R.id.numRowsInput);
        numColsSpinner=findViewById(R.id.numColumnsInput);
        percentMinesSpinner=findViewById(R.id.percentMinesInput);
        uncColorSpinner=findViewById(R.id.uncColorInput);
        covColorSpinner=findViewById(R.id.covColorInput);
        susColorSpinner=findViewById(R.id.SusColorInput);
        mineColorSpinner=findViewById(R.id.mineColorInput);

        //setting up each spinner with their own set of array list
        setupSpinner(numRowsSpinner,R.array.numRows);
        setupSpinner(numColsSpinner,R.array.numCols);
        setupSpinner(percentMinesSpinner,R.array.percentMines);
        setupSpinner(uncColorSpinner,R.array.uncList);
        setupSpinner(covColorSpinner,R.array.covList);
        setupSpinner(susColorSpinner,R.array.susList);
        setupSpinner(mineColorSpinner,R.array.mineList);
    }


    public void goToGameScreen(View view) {
        Intent intent = new Intent(settingScreen.this, gameScreen.class);

        //Send numeric settings
        intent.putExtra("numRows", Integer.parseInt(numRowsSpinner.getSelectedItem().toString()));
        intent.putExtra("numCols", Integer.parseInt(numColsSpinner.getSelectedItem().toString()));
        intent.putExtra("percentMines", Integer.parseInt(percentMinesSpinner.getSelectedItem().toString()));

        //Send color settings
        intent.putExtra("uncColor", uncColorSpinner.getSelectedItem().toString());
        intent.putExtra("covColor", covColorSpinner.getSelectedItem().toString());
        intent.putExtra("susColor", susColorSpinner.getSelectedItem().toString());
        intent.putExtra("mineColor", mineColorSpinner.getSelectedItem().toString());

        startActivity(intent);
    }

}

