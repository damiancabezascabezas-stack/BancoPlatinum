package com.platinum.steps;

import com.platinum.pages.LoginPage;

import io.cucumber.java.After;
import io.cucumber.java.Before;

import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.*;

public class LoginSteps {

    private WebDriver driver;
    private LoginPage loginPage;

    private final String url = System.getProperty(
        "platinum.url",
        "http://localhost:8085/CtaCorriente/login"
    );

    @Before
    public void configurarNavegador() {

        ChromeOptions opciones = new ChromeOptions();

        opciones.addArguments("--window-size=1366,900");

        if (Boolean.parseBoolean(
                System.getProperty("platinum.headless", "false")
        )) {

            opciones.addArguments("--headless=new");
        }

        driver = new ChromeDriver(opciones);

        loginPage = new LoginPage(driver);

        System.out.println(
            "Navegador Chrome iniciado correctamente."
        );
    }

    @Dado("que el ejecutivo accede a la página de inicio de sesión")
    public void accederPaginaLogin() {

        loginPage.abrirPagina(url);

        System.out.println(
            "Pagina de inicio de sesion cargada."
        );
    }

    @Cuando("ingresa las credenciales válidas registradas en la base de datos")
    public void ingresarCredencialesValidas() {

        String usuario = System.getenv(
            "PLATINUM_TEST_USER"
        );

        String password = System.getenv(
            "PLATINUM_TEST_PASSWORD"
        );

        if (usuario == null || usuario.isBlank()) {
            usuario = "ejecutivo";
        }

        if (password == null || password.isBlank()) {
            password = "Platinum123*";
        }

        loginPage.ingresarUsuario(usuario);
        loginPage.ingresarPassword(password);

        System.out.println(
            "Credenciales de prueba ingresadas."
        );
    }

    @Cuando("ingresa el usuario {string} y la contraseña {string}")
    public void ingresarCredencialesIncorrectas(
            String usuario,
            String password
    ) {

        loginPage.ingresarUsuario(usuario);
        loginPage.ingresarPassword(password);

        System.out.println(
            "Credenciales incorrectas ingresadas."
        );
    }

    @Y("presiona el botón de iniciar sesión")
    public void presionarBotonLogin() {

        loginPage.iniciarSesion();
    }

    @Entonces("el sistema permite acceder al panel principal")
    public void verificarAccesoCorrecto() {

        assertTrue(
            loginPage.verificarDashboard(),
            "El ejecutivo debe acceder al panel principal."
        );

        System.out.println(
            "PRUEBA EXITOSA: Inicio de sesion correcto."
        );
    }

    @Entonces("el sistema muestra un mensaje de error")
    public void verificarAccesoIncorrecto() {

        assertTrue(
            loginPage.verificarMensajeError(),
            "El sistema debe mostrar un mensaje de error."
        );

        System.out.println(
            "Mensaje del sistema: "
            + loginPage.obtenerMensajeError()
        );
    }

    @Y("permanece en la página de inicio de sesión")
    public void verificarPermanenciaLogin() {

        assertTrue(
            loginPage.verificarPaginaLogin(),
            "El usuario debe permanecer en el inicio de sesion."
        );

        System.out.println(
            "PRUEBA EXITOSA: Credenciales incorrectas rechazadas."
        );
    }

    @After
    public void cerrarNavegador() {

        if (driver != null) {

            driver.quit();

            System.out.println(
                "Navegador cerrado correctamente."
            );
        }
    }
}