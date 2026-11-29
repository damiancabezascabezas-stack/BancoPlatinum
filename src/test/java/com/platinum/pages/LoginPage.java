package com.platinum.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By campoUsuario = By.cssSelector(
        "input[name='usuario'], " +
        "input[name='nombreUsuario'], " +
        "input[name='username']"
    );

    private final By campoPassword = By.cssSelector(
        "input[type='password']"
    );

    private final By botonLogin = By.cssSelector(
        "button[type='submit'], input[type='submit']"
    );

    private final By mensajeError = By.id("mensajeError");

    public LoginPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
            driver,
            Duration.ofSeconds(15)
        );
    }

    public void abrirPagina(String url) {

        driver.get(url);

        wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                campoUsuario
            )
        );
    }

    public void ingresarUsuario(String usuario) {

        WebElement elemento = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                campoUsuario
            )
        );

        elemento.clear();
        elemento.sendKeys(usuario);
    }

    public void ingresarPassword(String password) {

        WebElement elemento = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                campoPassword
            )
        );

        elemento.clear();
        elemento.sendKeys(password);
    }

    public void iniciarSesion() {

        wait.until(
            ExpectedConditions.elementToBeClickable(
                botonLogin
            )
        ).click();
    }

    public boolean verificarDashboard() {

        return wait.until(
            ExpectedConditions.urlContains("/dashboard")
        );
    }

    public boolean verificarMensajeError() {

        WebElement elemento = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                mensajeError
            )
        );

        return elemento.isDisplayed()
            && !elemento.getText().trim().isEmpty();
    }

    public String obtenerMensajeError() {

        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                mensajeError
            )
        ).getText();
    }

    public boolean verificarPaginaLogin() {

        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                campoUsuario
            )
        ).isDisplayed()
        && driver.getCurrentUrl().contains("/login");
    }
}