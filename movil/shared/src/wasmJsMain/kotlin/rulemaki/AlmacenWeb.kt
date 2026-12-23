@file:OptIn(ExperimentalWasmJsInterop::class)

package rulemaki

import rulemaki.datos.Almacen

private fun leerClave(clave: String): String? = js("localStorage.getItem(clave)")
private fun guardarClave(clave: String, texto: String): Unit = js("{ localStorage.setItem(clave, texto); }")

/** Almacenamiento del navegador. La clave lleva el nombre de la app porque el dominio tiene otras webs. */
class AlmacenWeb : Almacen {
    override fun leer(): String? = leerClave("rulemaki.datos")
    override fun guardar(texto: String) = guardarClave("rulemaki.datos", texto)
}
