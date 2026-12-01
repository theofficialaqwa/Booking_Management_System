# Room photos

The screens show a grey placeholder block until a picture exists here. Nothing
else has to change: `RoomPhotos` looks the file up on every screen refresh.

## File names

One PNG per room type, named from the type with spaces turned into underscores:

| Room type | File to drop in |
|---|---|
| Compact Single | `room_compact_single.png` |
| Twin Room | `room_twin_room.png` |
| Big Room | `room_big_room.png` |
| Family Room | `room_family_room.png` |
| Large Family | `room_large_family.png` |
| Family Suite | `room_family_suite.png` |

If a type is renamed in `Hotel.setupRooms()`, rename its picture too - the
placeholder prints the exact path it is waiting for, so a mismatch is visible
on screen instead of silent.

## Size

Landscape works best: about 1200 x 900. The picture is scaled to fit the block
it lands in, so a larger file is fine, just not sharper. Keep the file small
(a few hundred KB) so the app stays quick to start.

## Where they appear

- Screen 1 (Home) - the spotlight block, one room type at random per visit
- Screen 3 (Registration) - the type currently chosen in the combo
- Screen 7 (Room data, admin) - the type selected in the radio list
