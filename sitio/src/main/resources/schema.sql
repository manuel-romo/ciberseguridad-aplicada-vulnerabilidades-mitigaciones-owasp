DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    usuario    VARCHAR(50)  NOT NULL UNIQUE,
    contrasena VARCHAR(100) NOT NULL,
    nombre     VARCHAR(100),
    rol        VARCHAR(20) DEFAULT 'usuario'
);

DROP TABLE IF EXISTS publicaciones;

CREATE TABLE publicaciones (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    autor     VARCHAR(50),
    contenido VARCHAR(1000),
    creado    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Fotos de perfil. A diferencia de las otras tablas, esta no se borra al arrancar,
-- para que la foto de cada usuario se conserve entre reinicios del servidor.
-- Se guarda la URL, no la imagen, y se relaciona con el usuario por su nombre de usuario.
CREATE TABLE IF NOT EXISTS fotos_perfil (
    usuario     VARCHAR(50)  NOT NULL PRIMARY KEY,
    url         VARCHAR(500) NOT NULL,
    actualizado TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
