# language: es

Característica: Inicio de sesión en Banco Platinum

  Como ejecutivo del Banco Platinum
  Quiero iniciar sesión en el sistema
  Para acceder a las operaciones bancarias autorizadas

  Antecedentes:
    Dado que el ejecutivo accede a la página de inicio de sesión

  @LoginCorrecto
  Escenario: Inicio de sesión con credenciales correctas
    Cuando ingresa las credenciales válidas registradas en la base de datos
    Y presiona el botón de iniciar sesión
    Entonces el sistema permite acceder al panel principal

  @LoginIncorrecto
  Escenario: Inicio de sesión con credenciales incorrectas
    Cuando ingresa el usuario "usuarioIncorrecto" y la contraseña "claveIncorrecta"
    Y presiona el botón de iniciar sesión
    Entonces el sistema muestra un mensaje de error
    Y permanece en la página de inicio de sesión