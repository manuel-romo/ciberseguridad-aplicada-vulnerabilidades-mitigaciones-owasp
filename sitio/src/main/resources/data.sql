INSERT INTO usuarios (usuario, contrasena, nombre, rol) VALUES
('Admin',   'Sup3rS3creta!', 'Administrador',   'admin'),
('Ana',     'ana123',        'Ana López',       'usuario'),
('Beto',    'beto123',       'Beto Ruiz',       'usuario'),
('Carla',   'carla123',      'Carla Nava',      'usuario'),
('Diego',   'diego123',      'Diego Fierro',    'usuario'),
('Mariana', 'mariana123',    'Mariana Soto',    'usuario'),
('Luis',    'luis123',       'Luis Méndez',     'usuario');

INSERT INTO publicaciones (autor, contenido) VALUES
('Beto',    '¡Bienvenidos al muro de la demo!'),
('Ana',     'Hola a todos, ya probé la sección de perfil y se ve bien.'),
('Carla',   'Me gusta mucho el diseño del sitio.'),
('Diego',   '¿Alguien sabe cada cuánto se actualizan las publicaciones?'),
('Mariana', 'Muy claro el ejemplo de inyección SQL, se entiende el riesgo.'),
('Luis',    'Recuerden revisar la tríada CID antes de la presentación.'),
('Beto',    'Gran trabajo de equipo, el muro quedó muy completo.'),
('Ana',     'Saludos desde el área de pruebas.');

-- Fotos de perfil precargadas. INSERT IGNORE solo agrega la foto si el usuario aún no tiene una,
-- de modo que una foto cambiada desde el Perfil se conserva entre reinicios.
INSERT IGNORE INTO fotos_perfil (usuario, url) VALUES
('Admin',   'https://randomuser.me/api/portraits/men/32.jpg'),
('Ana',     'https://randomuser.me/api/portraits/women/44.jpg'),
('Beto',    'https://randomuser.me/api/portraits/men/46.jpg'),
('Carla',   'https://randomuser.me/api/portraits/women/68.jpg'),
('Diego',   'https://randomuser.me/api/portraits/men/75.jpg'),
('Mariana', 'https://randomuser.me/api/portraits/women/26.jpg'),
('Luis',    'https://randomuser.me/api/portraits/men/11.jpg');