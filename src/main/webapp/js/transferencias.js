document.addEventListener("DOMContentLoaded", function () {

    const cuenta = document.getElementById("idCuenta");

    const destinatario = document.getElementById("rutDueno");

    const monto = document.getElementById("monto");

    const saldoDisponible =
        document.getElementById("saldoDisponible");

    const saldoRestante =
        document.getElementById("saldoRestante");

    const alertaSaldo =
        document.getElementById("alertaSaldo");

    const btnTransferir =
        document.getElementById("btnTransferir");

    const formulario =
        document.getElementById("formTransferencia");

    const formatoMoneda = new Intl.NumberFormat("es-CL", {

        style: "currency",

        currency: "CLP",

        maximumFractionDigits: 2

    });

    function obtenerSaldo() {

        const opcion =
            cuenta.options[cuenta.selectedIndex];

        if (!opcion || !opcion.value) {

            return 0;
        }

        return Number(opcion.dataset.saldo || 0);
    }

    function actualizarSaldo() {

        const saldo = obtenerSaldo();

        const montoIngresado = Number(monto.value || 0);

        const restante = saldo - montoIngresado;

        saldoDisponible.textContent =
            formatoMoneda.format(saldo);

        saldoRestante.textContent =
            formatoMoneda.format(restante);

        const saldoInsuficiente =
            cuenta.value !== ""
            && montoIngresado > saldo;

        alertaSaldo.hidden = !saldoInsuficiente;

        saldoRestante.classList.toggle(
            "texto-rojo",
            saldoInsuficiente
        );

        saldoRestante.classList.toggle(
            "texto-verde",
            !saldoInsuficiente
        );

        btnTransferir.disabled =
            saldoInsuficiente
            || cuenta.options.length <= 1
            || destinatario.options.length <= 1;

        return !saldoInsuficiente;
    }

    cuenta.addEventListener("change", actualizarSaldo);

    monto.addEventListener("input", actualizarSaldo);

    formulario.addEventListener("submit", function (evento) {

        const saldoValido = actualizarSaldo();

        if (!saldoValido) {

            evento.preventDefault();

            return;
        }

        const montoIngresado = Number(monto.value);

        if (!Number.isFinite(montoIngresado)
                || !Number.isInteger(montoIngresado)
                || montoIngresado <= 0) {

            evento.preventDefault();

            alert("Debe ingresar un monto válido.");

            return;
        }

        const mensaje =
            "¿Confirma realizar una transferencia por "
            + formatoMoneda.format(montoIngresado)
            + "?";

        if (!window.confirm(mensaje)) {

            evento.preventDefault();
        }

    });

    actualizarSaldo();

});