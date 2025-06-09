package com.example.ndcalc

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

private const val TAG = "MainActivity"
private const val INITIAL_FILTER_PROGRESS = 0
private val ND_FILTERS = arrayOf(8, 64, 512, 1000, 2000)

class MainActivity : AppCompatActivity() {
    private lateinit var shutterSpeedInput: EditText
    private lateinit var ndFilterSeekBar: SeekBar
    private lateinit var ndFilterLabel: TextView
    private lateinit var cplSwitch: Switch
    private lateinit var resultsView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        shutterSpeedInput = findViewById(R.id.shutterSpeedInput)
        ndFilterSeekBar= findViewById(R.id.ndFilterSeekBar)
        ndFilterLabel= findViewById(R.id.ndFilterLabel)
        cplSwitch = findViewById(R.id.cplSwitch)
        resultsView = findViewById(R.id.resultView)

        ndFilterSeekBar.progress = INITIAL_FILTER_PROGRESS
        ndFilterSeekBar.max = ND_FILTERS.size - 1
        ndFilterLabel.text = buildString {
            append("ND ")
            append(ND_FILTERS[INITIAL_FILTER_PROGRESS])
        }

        ndFilterSeekBar.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                Log.i(TAG, "onProgressChanged $progress")
                var nd = ND_FILTERS[progress]
                ndFilterLabel.text = buildString {
                    append("ND ")
                    append(nd)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })
    }
}