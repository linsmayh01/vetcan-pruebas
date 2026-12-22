<?php
require 'conexion.php';
$error = '';
$mensaje = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $nombre = trim($_POST['nombre'] ?? '');
    $usuario = trim($_POST['usuario'] ?? '');
    $clave = $_POST['clave'] ?? '';
    if ($nombre === '' || $usuario === '' || $clave === '') {
        $error = 'Complete todos los campos';
    } else {
        $sql = $conexion->prepare('SELECT id FROM usuarios WHERE usuario = ?');
        $sql->bind_param('s', $usuario);
        $sql->execute();
        if ($sql->get_result()->fetch_assoc()) {
            $error = 'El usuario ya existe';
        } else {
            $sql = $conexion->prepare("INSERT INTO usuarios (usuario, clave, nombre, rol) VALUES (?, ?, ?, 'Veterinario')");
            $sql->bind_param('sss', $usuario, $clave, $nombre);
            $sql->execute();
            $mensaje = 'Cuenta creada para ' . $usuario;
        }
    }
}
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Crear cuenta - VetCan</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header><h1>VetCan · Clínica veterinaria</h1></header>
<main style="max-width:420px">
    <form class="tarjeta" method="post">
        <h2 id="titulo" style="margin-top:0">Crear cuenta</h2>
        <label for="nombre">Nombre completo</label>
        <input type="text" id="nombre" name="nombre">
        <label for="usuario">Usuario</label>
        <input type="text" id="usuario" name="usuario">
        <label for="clave">Clave</label>
        <input type="password" id="clave" name="clave">
        <p style="margin:16px 0 0"><button id="btnRegistrar" type="submit" class="verde">Crear cuenta</button></p>
        <p id="error" class="error"><?= e($error) ?></p>
        <?php if ($mensaje): ?><div id="mensaje" class="ok"><?= e($mensaje) ?></div><?php endif; ?>
        <p class="estado"><a id="enlaceLogin" href="login.php">Volver al inicio de sesión</a></p>
    </form>
</main>
</body>
</html>
