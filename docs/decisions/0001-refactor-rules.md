# ADR 0001: reglas de la refactorización Redbird

- Estado: aceptada
- Fecha: 2026-12-24
- Base congelada: `legacy-base` (`d82293935ad7c6935b7cb73b8f4f73a00f73c051`)

## Contexto

Lazarus es un núcleo HCF de 655 clases Java 8 para Spigot 1.7.10/1.8.8. Tiene estado estático global extendido, 21 de 23 paquetes de primer nivel dentro de un mismo componente fuertemente conexo y ninguna prueba automatizada. El objetivo es cambiar la arquitectura sin cambiar el comportamiento observable.

## Decisiones

1. El alcance es estructural. Los errores encontrados se registran y corrigen en cambios separados.
2. La identidad de ejecución se conserva: nombre de plugin `Lazarus`, clase principal, carpeta de datos, comandos, permisos, mensajes, eventos y canales.
3. Los identificadores nuevos se escriben en inglés. La documentación puede escribirse en español.
4. El código nuevo o migrado no lleva comentarios de ningún tipo. La intención se expresa con nombres, métodos pequeños y pruebas. Las explicaciones viven en `docs/`.
5. La arquitectura sigue KISS: módulos por funcionalidad, contratos solo en fronteras reales, dependencias explícitas por constructor y ninguna abstracción especulativa.
6. `Nucleo` es una instancia propiedad del bootstrap. Los módulos no se buscan entre sí por nombre ni usan singletons.
7. Se mantiene un solo artefacto Maven de producción. Los paquetes se separan en `core`, `platform`, `modules` y `compat`.
8. `factions` y `claims` comparten módulo y dueño de datos. La separación interna es de API, no de transacción.
9. La persistencia se implementa por composición con repositorios JSON y Mongo detrás de contratos propios. No se hereda de managers de dominio.
10. El comportamiento se fija con pruebas de caracterización y trazas doradas obtenidas del código congelado. Las pruebas equivalentes se ejecutan contra el legado y contra Redbird con los mismos identificadores de escenario.
11. MockBukkit se usa en pruebas de integración rápida solo si la versión objetivo es compatible. Los pasos NMS, paquetes, hilos y plugins externos se verifican en servidor real.
12. Como máximo cinco subagentes trabajan a la vez. Un archivo tiene un solo responsable de edición en cada momento.

## Consecuencias

- Cualquier diferencia de comportamiento frente a la traza legada falla hasta que se clasifique explícitamente.
- Un defecto legado se conserva durante la refactorización y queda anotado en el registro de errores.
- Las pruebas y el código de producción se modifican en pasos separados.
- No se actualizan Java, Spigot, MongoDB, Gson ni Lombok como parte de este trabajo.
