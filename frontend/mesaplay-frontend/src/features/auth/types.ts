export type RegisterRequest = {
  nombre: string;
  email: string;
  password: string;
  restauranteCodigo: string;
  codigoNoche: string;
};

export type LoginRequest = {
  email: string;
  password: string;
  restauranteCodigo: string;
  codigoNoche: string;
};

export type ForgotPasswordRequest = {
  email: string;
};

export type AuthResponse = {
  usuarioId: number;
  nombre: string;
  email: string;
  restauranteCodigo: string;
  restauranteNombre: string;
  mazoId: number;
  mazoNombre: string;
  sessionToken: string;
};

export type ForgotPasswordResponse = {
  message: string;
  resetTokenPreview?: string;
};
