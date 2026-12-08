package com.buttow.conteudo

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class CadastroActivity : AppCompatActivity() {

    private val banco = FirebaseDatabase.getInstance()
    private val conteudosRef = banco.getReference("conteudos")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)

        val campoTitulo: EditText = findViewById(R.id.campoTitulo)
        val campoCategoria: EditText = findViewById(R.id.campoCategoria)
        val campoAutor: EditText = findViewById(R.id.campoAutor)
        val campoCorpo: EditText = findViewById(R.id.campoCorpo)
        val textoResumo: TextView = findViewById(R.id.textoResumo)
        val botaoSalvar: Button = findViewById(R.id.botaoSalvar)

        botaoSalvar.setOnClickListener {
            val titulo: String = campoTitulo.text.toString().trim()
            val categoria: String = campoCategoria.text.toString().trim()
            val autor: String = campoAutor.text.toString().trim()
            val corpo: String = campoCorpo.text.toString().trim()
            val agora: Long = System.currentTimeMillis()

            if (titulo.isEmpty() || corpo.isEmpty()) {
                textoResumo.text = "Informe título e texto antes de publicar."
                return@setOnClickListener
            }

            val registro: Map<String, Any> = mapOf(
                "titulo" to titulo,
                "categoria" to categoria,
                "autor" to autor,
                "corpo" to corpo,
                "atualizadoEm" to agora
            )
            val novo = conteudosRef.push()
            novo.setValue(registro)
                .addOnSuccessListener {
                    textoResumo.text = montarResumo(titulo, categoria, autor, corpo, agora)
                    Toast.makeText(this, "Publicado em /conteudos", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { erro ->
                    textoResumo.text = erro.message
                }
        }
    }

    private fun montarResumo(
        titulo: String,
        categoria: String,
        autor: String,
        corpo: String,
        atualizadoEm: Long
    ): String {
        val caracteres: Int = corpo.length
        val rotulo: String = if (categoria.isEmpty()) "Sem categoria" else categoria
        val assinatura: String = if (autor.isEmpty()) "Autor não informado" else autor
        val marca: String = titulo.uppercase()
        val instante: Long = atualizadoEm
        return "$marca · $rotulo · $assinatura · $caracteres caracteres · $instante"
    }
}
