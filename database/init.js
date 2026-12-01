// Datos de ejemplo para GestionRefugios. Seguro para volver a ejecutar:
// solo reemplaza los documentos que usan los _id fijos definidos aquí.
const gestionRefugios = db.getSiblingDB("gestion_refugios");

const colecciones = [
  "animales",
  "adoptantes",
  "adopciones",
  "refugio",
];

const coleccionesExistentes = gestionRefugios.getCollectionNames();
for (const nombre of colecciones) {
  if (!coleccionesExistentes.includes(nombre)) {
    gestionRefugios.createCollection(nombre);
  }
}

const ids = {
  animales: {
    nala: ObjectId("650000000000000000000001"),
    coco: ObjectId("650000000000000000000002"),
    luna: ObjectId("650000000000000000000003"),
    max: ObjectId("650000000000000000000004"),
  },
  adoptantes: {
    ana: ObjectId("660000000000000000000001"),
    bruno: ObjectId("660000000000000000000002"),
    carla: ObjectId("660000000000000000000003"),
  },
  adopciones: {
    aprobada: ObjectId("670000000000000000000001"),
    pendiente: ObjectId("670000000000000000000002"),
    rechazada: ObjectId("670000000000000000000003"),
  },
  refugio: ObjectId("680000000000000000000001"),
};

const animales = [
  {
    _id: ids.animales.nala,
    nombre: "Nala",
    especie: "Perro",
    raza: "Mestiza",
    edad: 3,
    sexo: "Hembra",
    descripcion: "Sociable y acostumbrada a convivir con personas.",
    fechaIngreso: new Date("2025-01-15T10:00:00.000Z"),
    estado: "Adoptado",
    historialMedico: [
      {
        fecha: new Date("2025-01-16T09:00:00.000Z"),
        descripcion: "Revisión veterinaria inicial",
        tratamiento: "Desparasitación",
        observaciones: "Buen estado general.",
      },
      {
        fecha: new Date("2025-02-10T09:30:00.000Z"),
        descripcion: "Vacunación",
        tratamiento: "Vacuna polivalente",
        observaciones: "Próxima revisión anual.",
      },
    ],
  },
  {
    _id: ids.animales.coco,
    nombre: "Coco",
    especie: "Gato",
    raza: "Común europeo",
    edad: 2,
    sexo: "Macho",
    descripcion: "Tranquilo y curioso.",
    fechaIngreso: new Date("2025-03-02T11:00:00.000Z"),
    estado: "Disponible",
    historialMedico: [
      {
        fecha: new Date("2025-03-03T08:30:00.000Z"),
        descripcion: "Revisión veterinaria inicial",
        tratamiento: "Ninguno",
        observaciones: "Sin incidencias.",
      },
    ],
  },
  {
    _id: ids.animales.luna,
    nombre: "Luna",
    especie: "Conejo",
    raza: "Enana",
    edad: 1,
    sexo: "Hembra",
    descripcion: "Animal tranquilo, apto para interior.",
    fechaIngreso: new Date("2025-04-20T12:00:00.000Z"),
    estado: "Disponible",
    historialMedico: [
      {
        fecha: new Date("2025-04-21T09:00:00.000Z"),
        descripcion: "Revisión veterinaria",
        tratamiento: "Control rutinario",
        observaciones: "Buen estado general.",
      },
    ],
  },
  {
    _id: ids.animales.max,
    nombre: "Max",
    especie: "Perro",
    raza: "Labrador",
    edad: 5,
    sexo: "Macho",
    descripcion: "En recuperación; requiere seguimiento veterinario.",
    fechaIngreso: new Date("2025-05-05T10:15:00.000Z"),
    estado: "Tratamiento",
    historialMedico: [
      {
        fecha: new Date("2025-05-06T09:00:00.000Z"),
        descripcion: "Inicio de tratamiento",
        tratamiento: "Reposo y medicación prescrita",
        observaciones: "Revisión de control programada.",
      },
    ],
  },
];

const adoptantes = [
  {
    _id: ids.adoptantes.ana,
    dni: "12345678Z",
    nombre: "Ana",
    apellidos: "García López",
    telefono: "600123456",
    direccion: "Calle Mayor 12, Madrid",
    email: "ana.garcia@example.com",
    fechaRegistro: new Date("2025-02-01T10:00:00.000Z"),
    preferencias: [
      { especie: "Perro", tamano: "Mediano", edadMaxima: 6 },
      { especie: "Gato", tamano: "Pequeño", edadMaxima: 4 },
    ],
  },
  {
    _id: ids.adoptantes.bruno,
    dni: "23456789D",
    nombre: "Bruno",
    apellidos: "Martín Ruiz",
    telefono: "611234567",
    direccion: "Avenida del Parque 8, Madrid",
    email: "bruno.martin@example.com",
    fechaRegistro: new Date("2025-03-10T12:30:00.000Z"),
    preferencias: [
      { especie: "Gato", tamano: "Pequeño", edadMaxima: 5 },
    ],
  },
  {
    _id: ids.adoptantes.carla,
    dni: "34567890X",
    nombre: "Carla",
    apellidos: "Sánchez Díaz",
    telefono: "622345678",
    direccion: "Plaza Nueva 4, Madrid",
    email: "carla.sanchez@example.com",
    fechaRegistro: new Date("2025-04-02T09:15:00.000Z"),
    preferencias: [
      { especie: "Conejo", tamano: "Pequeño", edadMaxima: 3 },
    ],
  },
];

const adopciones = [
  {
    _id: ids.adopciones.aprobada,
    animalId: ids.animales.nala,
    adoptanteId: ids.adoptantes.ana,
    fechaSolicitud: new Date("2025-02-05T10:00:00.000Z"),
    fechaResolucion: new Date("2025-02-12T14:00:00.000Z"),
    estado: "Aprobada",
    observaciones: "Adopción formalizada tras la entrevista.",
    seguimiento: [
      {
        fecha: new Date("2025-03-12T10:00:00.000Z"),
        descripcion: "Primer seguimiento",
        observaciones: "Adaptación favorable al nuevo hogar.",
      },
      {
        fecha: new Date("2025-04-12T10:30:00.000Z"),
        descripcion: "Segundo seguimiento",
        observaciones: "La convivencia continúa correctamente.",
      },
    ],
  },
  {
    _id: ids.adopciones.pendiente,
    animalId: ids.animales.coco,
    adoptanteId: ids.adoptantes.bruno,
    fechaSolicitud: new Date("2025-05-10T11:00:00.000Z"),
    fechaResolucion: null,
    estado: "Pendiente",
    observaciones: "Solicitud pendiente de revisión.",
    seguimiento: [],
  },
  {
    _id: ids.adopciones.rechazada,
    animalId: ids.animales.luna,
    adoptanteId: ids.adoptantes.carla,
    fechaSolicitud: new Date("2025-04-25T13:00:00.000Z"),
    fechaResolucion: new Date("2025-04-28T15:00:00.000Z"),
    estado: "Rechazada",
    observaciones: "Solicitud cerrada tras la valoración.",
    seguimiento: [],
  },
];

const refugio = {
  _id: ids.refugio,
  nombre: "Refugio Patas Amigas",
  fechaApertura: new Date("2018-06-01T08:00:00.000Z"),
  direccion: "Camino del Bosque 25, Madrid",
  cif: "G12345678",
  telefono: "910123456",
  email: "contacto@patasamigas.example",
};

function reemplazarEjemplos(nombreColeccion, documentos) {
  const coleccion = gestionRefugios.getCollection(nombreColeccion);
  for (const documento of documentos) {
    coleccion.replaceOne(
      { _id: documento._id },
      documento,
      { upsert: true },
    );
  }
}

reemplazarEjemplos("animales", animales);
reemplazarEjemplos("adoptantes", adoptantes);
reemplazarEjemplos("adopciones", adopciones);
reemplazarEjemplos("refugio", [refugio]);

print("Datos de ejemplo inicializados en gestion_refugios.");
for (const nombre of colecciones) {
  print(`${nombre}: ${gestionRefugios.getCollection(nombre).countDocuments()} documento(s)`);
}
