# ADR 0042: corte de Recipes

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`CustomRecipeHandler` (en `handlers`, registrado por `HandlerManager`) no tenía listeners ni estado: en su constructor comprobaba `Config.CHAIN_ARMOR_RECIPE_ENABLED` y, si era verdadero, registraba en `Bukkit` cuatro `ShapedRecipe` con resultado `Material.CHAINMAIL_HELMET/CHESTPLATE/LEGGINGS/BOOTS`, cantidad 1 y material de ingrediente `Config.CHAIN_ARMOR_RECIPE_MATERIAL` bajo la clave `A`; las formas eran `AAA|A A|   `, `A A|AAA|AAA`, `AAA|A A|A A` y `   |A A|A A`. `Config` cargaba `CHAIN_ARMOR_RECIPE.ENABLED` y `CHAIN_ARMOR_RECIPE.MATERIAL` desde `classes.yml`, aunque la sección de ejemplo está en `config.yml`; con los recursos por defecto `classes.yml` no contiene esa sección, por lo que `CHAIN_ARMOR_RECIPE_ENABLED` queda en falso y no se registra ninguna receta de malla en el arranque normal.

`GlisteringMelonHandler` (en `handlers`, registrado por `HandlerManager`) registraba en su constructor, si `Config.GLISTERING_MELON_CRAFTING` (`GLISTERING_MELON.EASY_CRAFTING` en `config.yml`) era verdadero, una `ShapelessRecipe` con resultado `new ItemStack(Material.SPECKLED_MELON, 1)` e ingredientes `Material.MELON` y `Material.GOLD_NUGGET` (ambos cantidad 1, en ese orden), añadida con `Bukkit.addRecipe`. Además escuchaba `CraftItemEvent` con `ignoreCancelled = true` y prioridad normal: si `event.getWhoClicked()` era `Player` y el resultado de `event.getRecipe()` era `Material.SPECKLED_MELON`, llamaba a `ItemUtils.updateInventory(player)` (`Tasks.sync(player::updateInventory)`). No tenía comandos, mensajes, configuración adicional ni persistencia.

## Decisión

- `modules/recipes` contiene los puertos `RecipesSettings` (`glisteringMelonEasyCrafting()`, `chainArmorRecipeEnabled()`, `chainArmorMaterial()`), `RecipesRegistrar` (`registerShapeless`, `registerShaped`) y `RecipesUpdater` (`updateInventory(Player)`); `RecipesService` (implementa `Listener`) y `RecipesModule`.
- `RecipesService.start()` registra primero las cuatro recetas de malla si están habilitadas (en el mismo orden y con las mismas formas/clave/material), luego la receta sin forma de melón si está habilitada (resultado `SPECKLED_MELON` cantidad 1, ingredientes `MELON` y `GOLD_NUGGET`), y después registra el listener; `stop()` desregistra el listener una vez y no elimina recetas del servidor (el legado no las retiraba). El listener conserva la anotación `ignoreCancelled = true`, la prioridad normal, las guardas de `Player` y tipo de resultado, y delega la actualización en el puerto.
- Adaptadores: `LegacyRecipesSettings` lee en vivo `Config.GLISTERING_MELON_CRAFTING`, `Config.CHAIN_ARMOR_RECIPE_ENABLED` y `Config.CHAIN_ARMOR_RECIPE_MATERIAL`; `LegacyRecipesRegistrar` construye `ShapelessRecipe`/`ShapedRecipe` con `ItemStack(result, amount)`, `addIngredient(1, material)` y `shape`/`setIngredient` y los añade con `Bukkit.addRecipe`; `LegacyRecipesUpdater` delega en `ItemUtils.updateInventory(player)`.
- `RecipesModule` se declara en `Lazarus` después de `netherPortalTrapModule` y antes de `handlerManager`, se construye en `startRecipesModule()` con los adaptadores y `BukkitListenerRegistrar`, y se detiene con `core.stop("recipes")` tras `netherportaltrap`. Se eliminan `CustomRecipeHandler` y `GlisteringMelonHandler` de `HandlerManager` y se borran las clases legadas.
- El arnés añade `rbh recipes <material> [data] [ingredient]`: consulta `Bukkit.getRecipesFor` sobre un `ItemStack` del material/data, imprime `recipes <material> data=<data> count=N` y líneas ordenadas que describen recetas con forma (`result`, `shape`, ingredientes ordenados por clave) o sin forma (`result`, conteo de ingredientes ordenado por material), con filtro opcional de ingrediente mediante `containsIngredient`.

## Rarezas preservadas

- Con los recursos por defecto, `Config.CHAIN_ARMOR_RECIPE_ENABLED` es falso porque `Config` lee la sección de `classes.yml` y esa sección sólo está en `config.yml`; las recetas de malla personalizadas con `IRON_FENCE` no se registran. La rama habilitada se conserva y se ejercita en unitarias mediante dobles; los escenarios verifican el comportamiento por defecto (ausencia de recetas con ingrediente `IRON_FENCE`) y que deshabilitar `GLISTERING_MELON.EASY_CRAFTING` sólo elimina la receta sin forma personalizada del melón.
- La receta de melón se registra como `ShapelessRecipe` además de la receta vanilla del servidor; en los dorados `SPECKLED_MELON` muestra `count=2` con `GLISTERING_MELON.EASY_CRAFTING: true` y `count=1` con `false`, con el resumen de la receta custom `shapeless ... ingredients=GOLD_NUGGET:1;MELON:1;`.
- En Spigot 1.7 el servidor expone una receta vanilla de malla con ingrediente `FIRE` que no existe en Paper 1.8; para evitar una diferencia cross-server ajena al plugin, el escenario filtra las consultas de malla por `IRON_FENCE`. La receta personalizada de melón y la vanilla coinciden entre versiones.
- El listener no cancela el evento y no envía mensajes; actualiza el inventario mediante `Tasks.sync` (programado en el hilo principal), comportamiento conservado por el adaptador `LegacyRecipesUpdater`.

## Verificación

- `mvn test` en la VPS: **1373/1373** pruebas verdes (14 nuevas de Recipes sobre las 1359 previas).
- JAR de Redbird probado: `sha256 4191345dcd220c7a1c38ee5405a587f3b2b7338ab72644b5af0ee4836b07cd55`.
- Suite `recipes` (2 escenarios): dorados del legado 4/4 GOLDEN en 27,2 s (Paper 13,0 s, Spigot 14,2 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 27,4 s (Paper 13,4 s, Spigot 14,0 s).
- Redbird en la VPS: 4/4 PASS en 28,5 s (Paper 14,2 s, Spigot 14,3 s), sin diferencias frente a los dorados. Los escenarios confirman `SPECKLED_MELON count=2` con la receta custom `shapeless ... GOLD_NUGGET:1;MELON:1;` por defecto y `count=1` con `EASY_CRAFTING: false`, la ausencia por defecto de recetas de malla con `IRON_FENCE` en los cuatro resultados y `BEDROCK count=0`.

## Límites conocidos

- Los escenarios reales cubren el registro por defecto de la receta custom de melón y su ausencia al deshabilitar `GLISTERING_MELON.EASY_CRAFTING`, la ausencia por defecto de recetas de malla con `IRON_FENCE` (rareza de configuración legada) y que un material sin receta devuelve `count=0`; no cubren la rama habilitada de malla porque requiere una sección ausente en `classes.yml` por defecto (se cubre en unitarias y en el adaptador). El `CraftItemEvent` y la actualización diferida de inventario se cubren con unitarias y adaptadores; el runner no observa paquetes de actualización de inventario ni ejecuta crafting real. No hay comandos, mensajes ni persistencia que cubrir.
