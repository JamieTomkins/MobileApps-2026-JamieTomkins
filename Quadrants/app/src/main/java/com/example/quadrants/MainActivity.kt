package com.example.quadrants

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.quadrants.ui.theme.QuadrantsTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuadrantsTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuadrantMain()
                }
            }
        }
    }
}

@Composable
fun QuadrantMain(){
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.weight(1f)){
            Quadrant(
                imagePainter = painterResource(R.drawable.ireland_background),
                title = stringResource(R.string.first_title),
                backgroundColor = colorResource(R.color.quadrant_1_bg),
                modifier = Modifier.weight(1f)
            )
            Quadrant(
                imagePainter = painterResource(R.drawable.france_background),
                title = stringResource(R.string.second_title),
                backgroundColor = colorResource(R.color.quadrant_2_bg),
                modifier = Modifier.weight(1f)
            )
        }
        Row(Modifier.weight(1f)){
            Quadrant(
                imagePainter = painterResource(R.drawable.peru_background),
                title = stringResource(R.string.third_title),
                backgroundColor = colorResource(R.color.quadrant_3_bg),
                modifier = Modifier.weight(1f)
            )
            Quadrant(
                imagePainter = painterResource(R.drawable.tanzania_background),
                title = stringResource(R.string.fourth_title),
                backgroundColor = colorResource(R.color.quadrant_4_bg),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun Quadrant(title:String, backgroundColor: Color, imagePainter: Painter, modifier: Modifier = Modifier) {

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(color = backgroundColor)
            .padding(16.dp)
    ) {
        Image(
            painter = imagePainter,
            contentDescription = title,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = title,
            modifier = Modifier.padding(bottom = 16.dp),
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun QuadrantsPreview() {
    QuadrantsTheme {
        QuadrantMain()
    }
}
