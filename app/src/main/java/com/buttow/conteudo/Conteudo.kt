package com.buttow.conteudo

data class Conteudo(
    val id: String = "",
    val titulo: String = "",
    val categoria: String = "",
    val autor: String = "",
    val corpo: String = "",
    val atualizadoEm: Long = 0L,
    val curtidas: Long = 0L
)
