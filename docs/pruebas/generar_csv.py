import random, unicodedata

random.seed(2026)
NOMBRES = ["Ana","Juan","Lucía","Martín","Sofía","Mateo","Valentina","Benjamín","Camila","Tomás","Martina","Joaquín",
           "Julieta","Santiago","Florencia","Facundo","Agustina","Nicolás","Micaela","Federico","Carolina","Gonzalo",
           "Paula","Ignacio","Rocío","Matías","Lorena","Diego","Victoria","Pablo","Daniela","Lautaro","Milagros","Bruno",
           "Celeste","Emiliano","Brenda","Franco","Natalia","Leandro","Gabriela","Hernán","Silvina","Marcos","Romina"]
APELLIDOS = ["González","Rodríguez","Gómez","Fernández","López","Díaz","Martínez","Pérez","García","Sánchez","Romero",
             "Sosa","Álvarez","Torres","Ruiz","Ramírez","Flores","Acosta","Benítez","Medina","Suárez","Herrera","Aguirre",
             "Pereyra","Gutiérrez","Giménez","Molina","Silva","Castro","Rojas","Ortiz","Núñez","Luna","Juárez","Cabrera",
             "Ríos","Ferreyra","Godoy","Morales","Domínguez","Moreno","Peralta","Vega","Carrizo","Quiroga","Castillo"]
EMPRESAS = ["Distribuidora","Comercial","Industrias","Panificadora","Ferretería","Textil","Mueblería","Supermercado","Logística","Farmacia"]
SUFIJOS = ["del Sur","Norte","Río de la Plata","San Telmo","Belgrano","Almagro","Pampa","Patagonia","Cuyo","Litoral"]
TIPOS = ["S.A.","S.R.L."]
HEADER = "TipoPersona,TipoDoc,Documento,Nombre/Razon Social,Email,Telefono"

def slug(s):
    s = unicodedata.normalize("NFKD", s).encode("ascii", "ignore").decode().lower()
    return "".join(c if c.isalnum() else "." for c in s).strip(".").replace("..", ".")

def cuit(prefijo, numero):
    base = f"{prefijo}{numero:08d}"
    pesos = [5,4,3,2,7,6,5,4,3,2]
    r = 11 - sum(int(d) * p for d, p in zip(base, pesos)) % 11
    dv = 0 if r == 11 else (9 if r == 10 else r)
    return f"{prefijo}-{numero:08d}-{dv}"

def telefono():
    return f"+54 11 {random.randint(4000,6999)}-{random.randint(1000,9999)}"

usados = set()
def persona(email):
    while True:
        dni = random.randint(20_000_000, 45_999_999)
        if dni not in usados:
            usados.add(dni); break
    nombre = f"{random.choice(NOMBRES)} {random.choice(APELLIDOS)}"
    return ["HUMANA", "DNI", str(dni), nombre, email(nombre, dni), telefono()]

def juridica(email):
    while True:
        n = random.randint(10_000_000, 79_999_999)
        if ("J", n) not in usados:
            usados.add(("J", n)); break
    razon = f"{random.choice(EMPRESAS)} {random.choice(SUFIJOS)} {random.choice(TIPOS)}"
    return ["JURIDICA", "CUIT", cuit(30, n), razon, email(razon, n), telefono()]

def fila(i, email):
    return juridica(email) if i % 20 == 19 else persona(email)  # 5 % personas jurídicas

def escribir(nombre, filas):
    with open(nombre, "w", encoding="utf-8", newline="\n") as f:
        f.write(HEADER + "\n")
        for r in filas:
            f.write(",".join(r) + "\n")

# Precarga: 300 donantes (el flujo 1 los actualiza). Los 20 primeros reciben credenciales.
precarga = [fila(i, lambda n, d, i=i: f"facadimarco+pre{i + 1:03d}@gmail.com") for i in range(300)]
escribir("donantes-precarga.csv", precarga)

# Migración: los 300 de la precarga con otro teléfono + 10.200 nuevos.
existentes = [r[:5] + [telefono()] for r in precarga]
nuevos = []
for i in range(10_200):
    if i < 20:
        correo = lambda n, d, i=i: f"facadimarco+nuevo{i + 1:02d}@gmail.com"
    else:
        correo = lambda n, d: f"{slug(n)}.{d % 100000}@prueba.donatrack.ar"
    nuevos.append(fila(i, correo))
escribir("donantes-migracion.csv", existentes + nuevos)
print(len(precarga), len(existentes) + len(nuevos))
