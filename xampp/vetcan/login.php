<?php
require 'conexion.php';
$error = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $usuario = trim($_POST['usuario'] ?? '');
    $clave = $_POST['clave'] ?? '';
    if ($usuario === '' || $clave === '') {
        $error = 'Ingrese usuario y clave';
    } else {
        $sql = $conexion->prepare('SELECT id, nombre, rol, bloqueado FROM usuarios WHERE usuario = ? AND clave = ?');
        $sql->bind_param('ss', $usuario, $clave);
        $sql->execute();
        $fila = $sql->get_result()->fetch_assoc();
        if (!$fila) {
            $error = 'Usuario o clave incorrectos';
        } elseif ($fila['bloqueado']) {
            $error = 'Usuario bloqueado';
        } else {
            $_SESSION['id'] = $fila['id'];
            $_SESSION['nombre'] = $fila['nombre'];
            $_SESSION['rol'] = $fila['rol'];
            header('Location: panel.php');
            exit;
        }
    }
}
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Iniciar sesión - VetCan</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header><h1>VetCan · Clínica veterinaria</h1></header>
<main style="max-width:420px">
    <form class="tarjeta" method="post">
        <h2 id="titulo" style="margin-top:0">Iniciar sesión</h2>
        <label for="usuario">Usuario</label>
        <input type="text" id="usuario" name="usuario" class="campo" placeholder="Ejemplo: ana">
        <label for="clave">Clave</label>
        <input type="password" id="clave" name="clave" class="campo" placeholder="Su clave">
        <p class="fila"><input type="checkbox" id="recordar" name="recordar"><label for="recordar" class="inline">Recordarme</label></p>
        <p style="margin:16px 0 0"><button id="btnIngresar" type="submit">Ingresar</button></p>
        <p id="error" class="error"><?= e($error) ?></p>
        <p class="estado"><a id="enlaceAyuda" href="#">¿Olvidó su clave?</a></p>
        <p id="ayuda" class="estado"></p>
        <p class="estado">¿No tiene cuenta? <a id="enlaceRegistro" href="registro.php">Crear una cuenta</a></p>
    </form>
</main>
<script>
    document.getElementById('enlaceAyuda').addEventListener('click', function (ev) {
        ev.preventDefault();
        document.getElementById('ayuda').textContent = 'Contacte al administrador del sistema';
    });
</script>
</body>
</html>
