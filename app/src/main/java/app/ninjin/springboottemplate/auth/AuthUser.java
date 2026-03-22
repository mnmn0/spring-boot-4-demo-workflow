package app.ninjin.springboottemplate.auth;

record AuthUser(Long id, String email, String passwordHash) {}
