"""Comprueba las reglas de seguridad contra el proyecto de Firebase de verdad.

    python servidor/probar_reglas.py

Crea usuarios anónimos y una mesa de prueba, intenta hacer trampas y lo borra todo al terminar. Tarda medio minuto.
Hace falta haber publicado reglas.json. No necesita instalar nada.
"""
import json
import random
import re
import time
import urllib.error
import urllib.request
from pathlib import Path

CONFIGURACION = Path(__file__).parent.parent / "movil/shared/src/commonMain/kotlin/rulemaki/red/Configuracion.kt"
AHORA = {".sv": "timestamp"}
LETRAS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
fallos = 0


def dato(nombre):
    return re.search(rf'{nombre} = "(.*)"', CONFIGURACION.read_text(encoding="utf-8")).group(1)


SERVIDOR, CLAVE = dato("DIRECCION_SERVIDOR").rstrip("/"), dato("CLAVE_API")


def pedir(metodo, url, cuerpo=None):
    """Devuelve (código de respuesta, contenido)."""
    datos = None if cuerpo is None else json.dumps(cuerpo).encode()
    peticion = urllib.request.Request(url, datos, {"Content-Type": "application/json"}, method=metodo)
    try:
        with urllib.request.urlopen(peticion, timeout=15) as respuesta:
            return respuesta.status, json.loads(respuesta.read() or "null")
    except urllib.error.HTTPError as error:
        return error.code, error.read().decode()


def usuario():
    codigo, r = pedir("POST", f"https://identitytoolkit.googleapis.com/v1/accounts:signUp?key={CLAVE}", {"returnSecureToken": True})
    if codigo != 200:
        raise SystemExit(f"No se puede crear un usuario anónimo. ¿Está activado en Authentication?\n{r}")
    return r["localId"], r["idToken"]


def borrar_usuario(permiso):
    pedir("POST", f"https://identitytoolkit.googleapis.com/v1/accounts:delete?key={CLAVE}", {"idToken": permiso})


def probar(texto, permitido, metodo, permiso, ruta, cuerpo=None):
    global fallos
    codigo, _ = pedir(metodo, f"{SERVIDOR}/{ruta}.json" + (f"?auth={permiso}" if permiso else ""), cuerpo)
    bien = (codigo == 200) if permitido else (codigo in (400, 401, 403))
    fallos += not bien
    print(f"{'bien ' if bien else 'FALLO'}  {'puede   ' if permitido else 'no puede'}  {texto}" + ("" if bien else f"  (respuesta {codigo})"))


def jugador(nombre, asiento, **mas):
    return {"nombre": nombre, "sushi": "ONIGIRI", "accesorio": "NINGUNO", "asiento": asiento, "entrada": AHORA, **mas}


def mesa_nueva(anfitrion):
    return {
        "info": {"version": 1, "anfitrion": anfitrion, "creadaEn": AHORA, "partida": 1, "estado": "espera"},
        "asientos": {"s0": anfitrion},
        "jugadores": {anfitrion: jugador("Ana", "s0")},
        "visto": {anfitrion: AHORA},
    }


def main():
    ana, permiso_ana = usuario()
    luis, permiso_luis = usuario()
    eva, permiso_eva = usuario()
    codigo = "".join(random.SystemRandom().choice(LETRAS) for _ in range(6))
    mesa, retos = f"mesas/{codigo}", f"retos/{codigo}"

    def actor(nombre, permiso):
        """Los PATCH cambian varias rutas a la vez, como hace la app: «@» es la mesa y «#» sus retos."""
        def hacer(texto, permitido, metodo, ruta="@", cuerpo=None):
            def completa(r):
                return r.replace("@", mesa).replace("#", retos)
            if metodo == "PATCH":
                ruta, cuerpo = "", {completa(k): v for k, v in cuerpo.items()}
            probar(f"{nombre}: {texto}", permitido, metodo, permiso, completa(ruta), cuerpo)
        return hacer

    a, j, e = actor("Anfitriona", permiso_ana), actor("Jugador", permiso_luis), actor("De fuera", permiso_eva)

    def sentar(quien, nombre, asiento, **mas):
        return {f"@/jugadores/{quien}": jugador(nombre, asiento, **mas), f"@/asientos/{asiento}": quien}

    try:
        print("\nCrear y entrar")
        probar("Sin identidad: crear una mesa", False, "PUT", None, mesa, mesa_nueva(ana))
        j("crear una mesa a nombre de otra", False, "PUT", "@", mesa_nueva(ana))
        a("crear la mesa", True, "PATCH", cuerpo={"@": mesa_nueva(ana), "#": None})
        probar("Sin identidad: ver la mesa", False, "GET", None, mesa)
        probar("Ver la lista de mesas", False, "GET", permiso_luis, "mesas")
        probar("Ver toda la base de datos", False, "GET", permiso_ana, "")
        j("quedarse con una mesa ocupada", False, "PUT", "@", mesa_nueva(luis))
        j("ver la mesa con el código", True, "GET")
        j("sentarse en un sitio ocupado", False, "PATCH", cuerpo=sentar(luis, "Luis", "s0"))
        j("sentarse en el sitio 13", False, "PATCH", cuerpo=sentar(luis, "Luis", "s12"))
        j("entrar sin ocupar sitio", False, "PUT", f"@/jugadores/{luis}", jugador("Luis", "s1"))
        j("entrar con un nombre larguísimo", False, "PATCH", cuerpo=sentar(luis, "x" * 15, "s1"))
        j("sentarse", True, "PATCH", cuerpo={**sentar(luis, "Luis", "s1"), f"@/visto/{luis}": AHORA})
        j("ocupar dos sitios", False, "PUT", "@/asientos/s2", luis)
        j("cambiar su sushi", True, "PUT", f"@/jugadores/{luis}/sushi", "MAKI_PEPINO")
        j("quedarse sin nombre", False, "DELETE", f"@/jugadores/{luis}/nombre")
        j("cambiar el nombre de otra", False, "PUT", f"@/jugadores/{ana}/nombre", "Tonta")
        j("falsear su última señal", False, "PUT", f"@/visto/{luis}", 9999999999999)
        j("añadir invitados", False, "PATCH", cuerpo=sentar("mano-ABC234", "Abuela", "s2", aMano=True))
        a("añadir a alguien sin móvil", True, "PATCH", cuerpo=sentar("mano-ABC234", "Abuela", "s2", aMano=True))
        a("inventarse a alguien con móvil", False, "PATCH", cuerpo=sentar("inventado", "Falso", "s3"))
        a("cambiar el nombre de otro", False, "PUT", f"@/jugadores/{luis}/nombre", "Tonto")

        print("\nEl mando")
        j("coger el mando con la anfitriona delante", False, "PUT", "@/info/anfitrion", luis)
        a("dar el mando a un invitado sin móvil", False, "PUT", "@/info/anfitrion", "mano-ABC234")
        a("pasar el mando", True, "PUT", "@/info/anfitrion", luis)
        j("devolver el mando", True, "PUT", "@/info/anfitrion", ana)

        print("\nRetos de la app")
        j("quitar retos de la app", False, "PUT", "@/info/quitados", "s1")
        a("quitar retos de la app", True, "PUT", "@/info/quitados", "s1,s24")
        a("quitar algo que no es un reto", False, "PUT", "@/info/quitados", "s1,hola")
        a("ponerlos todos otra vez", True, "DELETE", "@/info/quitados")

        print("\nEmpezar y retos")
        j("empezar la partida", False, "PUT", "@/info/estado", "jugando")
        j("sumar piezas antes de empezar", False, "PUT", f"@/marcador/{luis}/piezas", 1)
        a("empezar la partida", True, "PUT", "@/info/estado", "jugando")
        a("quitar retos de la app con la partida empezada", False, "PUT", "@/info/quitados", "s1")
        j("escribir sus retos", True, "PATCH", cuerpo={f"#/{luis}": {"partida": 1, "r1": "Canta", "r2": "Baila"}, f"@/marcador/{luis}/listo": True})
        j("escribir seis retos", False, "PUT", f"#/{luis}", {"partida": 1, **{f"r{n}": "Canta" for n in range(1, 7)}})
        j("escribir un reto larguísimo", False, "PUT", f"#/{luis}", {"partida": 1, "r1": "x" * 101})
        j("escribir los retos de otra", False, "PUT", f"#/{ana}", {"partida": 1, "r1": "Canta"})
        e("escribir retos sin estar en la mesa", False, "PUT", f"#/{eva}", {"partida": 1, "r1": "Canta"})
        j("releer sus retos", True, "GET", f"#/{luis}")
        a("leer los retos de otro antes de la ruleta", False, "GET", f"#/{luis}")
        a("leer todos los retos antes de la ruleta", False, "GET", "#")

        print("\nComer")
        j("sumar piezas", True, "PUT", f"@/marcador/{luis}/piezas", 7)
        j("tener piezas negativas", False, "PUT", f"@/marcador/{luis}/piezas", -1)
        j("comer media pieza", False, "PUT", f"@/marcador/{luis}/piezas", 7.5)
        j("comer mil piezas", False, "PUT", f"@/marcador/{luis}/piezas", 1000)
        j("cambiar las piezas de otra", False, "PUT", f"@/marcador/{ana}/piezas", 0)
        j("contar por un invitado", False, "PUT", "@/marcador/mano-ABC234/piezas", 3)
        a("cambiar las piezas de quien tiene móvil", False, "PUT", f"@/marcador/{luis}/piezas", 0)
        a("contar por un invitado", True, "PUT", "@/marcador/mano-ABC234/piezas", 3)
        a("sumar piezas", True, "PUT", f"@/marcador/{ana}/piezas", 3)
        e("sumar piezas sin estar en la mesa", False, "PUT", f"@/marcador/{eva}/piezas", 1)
        j("hacer un gesto", True, "PUT", f"@/gestos/{luis}", {"tipo": "REIR", "momento": AHORA})
        j("hacer otro gesto sin esperar", False, "PUT", f"@/gestos/{luis}", {"tipo": "REIR", "momento": AHORA})
        j("hacer un gesto por otra", False, "PUT", f"@/gestos/{ana}", {"tipo": "REIR", "momento": AHORA})

        print("\nLlegar tarde e irse")
        e("llegar tarde", True, "PATCH", cuerpo={**sentar(eva, "Eva", "s3"), f"@/visto/{eva}": AHORA})
        e("desaparecer a mitad de partida", False, "PATCH", cuerpo={f"@/jugadores/{eva}": None, "@/asientos/s3": None, f"@/visto/{eva}": None})
        j("echar a otra", False, "PATCH", cuerpo={f"@/jugadores/{eva}": None, "@/asientos/s3": None})
        a("quitar a alguien y dejar su sitio ocupado", False, "DELETE", f"@/jugadores/{eva}")
        a("quitar a alguien", True, "PATCH", cuerpo={f"@/{r}": None for r in (f"jugadores/{eva}", "asientos/s3", f"visto/{eva}", f"marcador/{eva}", f"gestos/{eva}")})

        print("\nTerminar")
        j("terminar", True, "PATCH", cuerpo={f"@/marcador/{luis}/piezas": 8, f"@/marcador/{luis}/terminado": AHORA})
        j("seguir sumando tras terminar", False, "PUT", f"@/marcador/{luis}/piezas", 9)
        a("obligar a otro a volver a comer", False, "DELETE", f"@/marcador/{luis}/terminado")
        j("volver a comer", True, "PATCH", cuerpo={f"@/marcador/{luis}/terminado": None, f"@/marcador/{luis}/piezas": 9})
        j("dar por terminada a otra", False, "PUT", f"@/marcador/{ana}/terminado", AHORA)
        a("dar por terminado a otro", True, "PUT", f"@/marcador/{luis}/terminado", AHORA)
        a("terminar por un invitado", True, "PUT", "@/marcador/mano-ABC234/terminado", AHORA)
        cierre = {"@/info/estado": "clasificacion", "@/info/minimo": 3}
        time.sleep(11)
        a("cerrar con alguien comiendo", False, "PATCH", cuerpo=cierre)
        a("terminar", True, "PUT", f"@/marcador/{ana}/terminado", AHORA)
        a("cerrar sin esperar los 10 segundos", False, "PATCH", cuerpo=cierre)
        time.sleep(11)
        e("cerrar sin estar en la mesa", False, "PATCH", cuerpo=cierre)
        j("cerrar con un mínimo falso", False, "PATCH", cuerpo={**cierre, "@/info/minimo": 2})
        j("cerrar sin decir el mínimo", False, "PUT", "@/info/estado", "clasificacion")
        j("cerrar el recuento", True, "PATCH", cuerpo=cierre)
        j("volver a comer con el recuento cerrado", False, "DELETE", f"@/marcador/{luis}/terminado")
        e("entrar con el recuento cerrado", False, "PATCH", cuerpo=sentar(eva, "Eva", "s3"))
        a("quitar a alguien con el recuento cerrado", False, "PATCH", cuerpo={"@/jugadores/mano-ABC234": None, "@/asientos/s2": None})

        print("\nRuleta")
        giro = {"autor": luis, "reto": "r1", "texto": "Canta", "momento": AHORA}
        a("girar antes de tiempo", False, "PUT", f"@/ruleta/{ana}", giro)
        j("pasar a la ruleta", True, "PUT", "@/info/estado", "ruleta")
        a("leer los retos", True, "GET", "#")
        e("leer los retos sin estar en la mesa", False, "GET", "#")
        j("cambiar sus retos con la ruleta en marcha", False, "PUT", f"#/{luis}", {"partida": 1, "r1": "Nada"})
        j("girar sin haber perdido", False, "PUT", f"@/ruleta/{luis}", giro)
        j("girar por otra", False, "PUT", f"@/ruleta/{ana}", giro)
        a("inventarse un reto", False, "PUT", f"@/ruleta/{ana}", {**giro, "texto": "Nada"})
        a("girar", True, "PUT", f"@/ruleta/{ana}", giro)
        a("girar otra vez", False, "PUT", f"@/ruleta/{ana}", {**giro, "reto": "r2", "texto": "Baila"})
        a("borrar lo que le ha tocado", False, "DELETE", f"@/ruleta/{ana}")
        a("girar por un invitado", True, "PUT", "@/ruleta/mano-ABC234", {**giro, "autor": "sugerencias", "reto": "s1", "texto": "Organiza la próxima cena"})

        print("\nJugar otra vez y cerrar")
        otra = {"@/info/estado": "espera", "@/info/partida": 2, "@/info/minimo": None, "@/marcador": None, "@/gestos": None, "@/ruleta": None}
        j("empezar otra partida", False, "PATCH", cuerpo=otra)
        a("empezar otra sin borrar las piezas", False, "PATCH", cuerpo={"@/info/estado": "espera", "@/info/partida": 2, "@/info/minimo": None})
        a("empezar otra y quitar a un invitado", True, "PATCH", cuerpo={**otra, "@/jugadores/mano-ABC234": None, "@/asientos/s2": None})
        a("leer los retos de la partida anterior", False, "GET", "#")
        a("guardar cosas que no son del juego", False, "PUT", "@/otra", "hola")
        j("cerrar la mesa", False, "DELETE")
        a("irse sin pasar el mando", False, "PATCH", cuerpo={f"@/jugadores/{ana}": None, "@/asientos/s0": None, f"@/visto/{ana}": None})
        a("irse y pasar el mando", True, "PATCH", cuerpo={"@/info/anfitrion": luis, f"@/jugadores/{ana}": None, "@/asientos/s0": None, f"@/visto/{ana}": None})
        j("cerrar la mesa siendo ya anfitrión", True, "PATCH", cuerpo={"@": None, "#": None})
    finally:
        for permiso in (permiso_ana, permiso_luis):
            pedir("PATCH", f"{SERVIDOR}/.json?auth={permiso}", {mesa: None, retos: None})
        for permiso in (permiso_ana, permiso_luis, permiso_eva):
            borrar_usuario(permiso)

    print("\nTodo correcto." if fallos == 0 else f"\n{fallos} comprobaciones han fallado. No publiques la app hasta arreglarlo.")
    raise SystemExit(fallos != 0)


if __name__ == "__main__":
    main()
