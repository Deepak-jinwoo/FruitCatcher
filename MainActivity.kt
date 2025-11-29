package com.example.deepaksfirstapp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private var score = 0
    private var missed = 0
    private val maxMissed = 5

    private lateinit var basket: ImageView
    private lateinit var scoreText: TextView
    private lateinit var gameOverText: TextView
    private lateinit var layout: FrameLayout

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        basket = findViewById(R.id.basket)
        scoreText = findViewById(R.id.scoreText)
        gameOverText = findViewById(R.id.gameOverText)
        layout = findViewById(R.id.gameLayout)

        basket.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_MOVE) {
                val newX = event.rawX - basket.width / 2
                basket.x = newX.coerceIn(0f, (layout.width - basket.width).toFloat())
            }
            true
        }

        layout.post { dropFruit() }
    }

    private fun dropFruit() {
        if (missed >= maxMissed) {
            gameOverText.visibility = TextView.VISIBLE
            return
        }

        val fruit = ImageView(this)
        val fruitImages = listOf(R.drawable.apple, R.drawable.banana, R.drawable.orange)
        fruit.setImageResource(fruitImages.random())
        layout.addView(fruit)

        val minX = 50
        val maxX = (layout.width - 50 - basket.width).coerceAtLeast(50)
        val xPos = Random.nextInt(minX, maxX)
        fruit.x = xPos.toFloat()
        fruit.y = 0f

        fruit.animate()
            .translationY(layout.height.toFloat())
            .setDuration(2000)
            .withEndAction {
                val basketLeft = basket.x
                val basketRight = basket.x + basket.width
                val fruitCenter = fruit.x + fruit.width / 2

                if (fruitCenter in basketLeft..basketRight) {
                    score++
                    scoreText.text = "Score: $score"
                } else {
                    missed++
                    if (missed >= maxMissed) {
                        gameOverText.visibility = TextView.VISIBLE
                        layout.removeView(fruit)
                        return@withEndAction
                    }
                }

                layout.removeView(fruit)
                handler.post { dropFruit() }
            }
    }
}