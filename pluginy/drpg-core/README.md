# DRPG-Core

Rdzeń trybu DungeonsRPG. Na razie jeden moduł: sloty.

## Moduł sloty

Blokuje sloty 1-4 hotbara (należą do umiejętności). W slotach leży niewidoczny znacznik
(model `drpg:pusty` z paczki zasobów), którego nie da się przenieść, wyrzucić ani podmienić,
a wybranie slotu 1-4 jest cofane. Tryb kreatywny i obserwatora są domyślnie pomijane
(`sloty.pomijaj-creative` w config.yml). Po wyłączeniu pluginu znaczniki znikają graczom online.

Budowanie: repo Papera jest niedostępne w chmurze, więc jar w `build/` jest skompilowany
(Java 21) na atrapach API Bukkit. Docelowo build w GitHub Actions.
