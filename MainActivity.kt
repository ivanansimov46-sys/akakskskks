package bench.anim

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {

    private lateinit var animSpinner: Spinner
    private lateinit var secondSpinner: Spinner
    private lateinit var listView: ListView
    private lateinit var status: TextView
    private val items = mutableListOf<Schedule>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        animSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                (1..71).map { "/anim $it" }
            )
        }

        secondSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                (1..9).map { "на $it сек" }
            )
        }

        val addBtn = Button(this).apply { text = "добавить в список" }
        val startBtn = Button(this).apply { text = "СТАРТ" }
        val stopBtn = Button(this).apply { text = "СТОП" }
        val accBtn = Button(this).apply { text = "включить доступ" }

        status = TextView(this).apply { text = "не запущено" }

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        listView = ListView(this).apply { adapter = this@MainActivity.adapter }

        addBtn.setOnClickListener {
            val anim = animSpinner.selectedItemPosition + 1
            val sec = secondSpinner.selectedItemPosition + 1
            if (items.any { it.animIndex == anim && it.fireAtSecond == sec }) return@setOnClickListener
            items.add(Schedule(anim, sec))
            refresh()
        }

        listView.setOnItemLongClickListener { _, _, pos, _ ->
            items.removeAt(pos); refresh(); true
        }

        accBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        startBtn.setOnClickListener {
            if (items.isEmpty()) {
                status.text = "список пуст"; return@setOnClickListener
            }
            AnimService.pendingSchedule = items.toList()
            status.text = "запущено: ${items.size} задач"
        }

        stopBtn.setOnClickListener {
            AnimService.pendingSchedule = emptyList()
            status.text = "остановлено"
        }

        root.addView(TextView(this).apply { text = "Команда" })
        root.addView(animSpinner)
        root.addView(TextView(this).apply { text = "Когда слать" })
        root.addView(secondSpinner)
        root.addView(addBtn)
        root.addView(listView)
        root.addView(accBtn)
        root.addView(startBtn)
        root.addView(stopBtn)
        root.addView(status)
        setContentView(root)
    }

    private fun refresh() {
        adapter.clear()
        adapter.addAll(items.map { "${it.animIndex} — на ${it.fireAtSecond} сек" })
        adapter.notifyDataSetChanged()
    }
}
