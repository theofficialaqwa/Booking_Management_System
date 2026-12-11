# Room photos

The screens show a grey placeholder block until a picture exists here. Nothing
else has to change: `RoomPhotos` looks the file up on every screen refresh.

## File names

One JPG per room type, named from the type with spaces turned into underscores:

| Room type | File |
|---|---|
| Compact Single | `room_compact_single.jpg` |
| Twin Room | `room_twin_room.jpg` |
| Big Room | `room_big_room.jpg` |
| Family Room | `room_family_room.jpg` |
| Large Family | `room_large_family.jpg` |
| Family Suite | `room_family_suite.jpg` |

`RoomPhotos.path()` builds the name from the type, so a new room type needs a
new file with the matching name. If a type is renamed in `Hotel.setupRooms()`,
rename its picture too - the placeholder prints the exact path it is waiting
for, so a mismatch is visible on screen instead of silent.

## Size

Landscape works best: about 1200 x 900. The picture is scaled to fit the block
it lands in, so a larger file is fine, just not sharper. Keep the file small
(a few hundred KB) so the app stays quick to start.

## Where they appear

- Home - the spotlight block, one room type at random per visit
- Register / check-in - the type currently chosen in the combo box
- Room data (admin) - the type selected in the radio list
