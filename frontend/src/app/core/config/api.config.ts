// Define la dirección base del backend.
// Los servicios la utilizarán para construir las peticiones a la API.
export const API_URL = 'http://localhost:8081/api';
//api usada para prueba remota con la port de vs code se debe habilitar dicha api para consultar 
//export const API_URL = 'https://vtczzl75-8081.brs.devtunnels.ms/api';
// Define las opciones del tipo de persona.
// Debemos comprobar que sus valores coincidan con los que acepta el backend.
export const PERSON_TYPES = [
  { value: 'Administrativo', label: 'Administrativo' },
  { value: 'Público', label: 'Público' },
];
