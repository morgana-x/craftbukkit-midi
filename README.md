## Midibox CraftBukkit 1060
Allows you to create a MidiBoxes from noteblocks

## usage
Make a MidiBox by right clicking a noteblock with a Diamond

Right click the box's sign to change selection, Left click to select
## config
Put your midi files inside the generated `plugins\MidiPlayer\midi` folder<br>
Supports sub directories

Configuration: `plugins\MidiPlayer\config.yml`

## notes
Obviously being b1.7.3, the range of sounds possible is quite limited, basic piano, guitar and drum support

## upload commands
Uploading is restricted to the MidiUpload permission, OP+ by default

See configurable limits (max size, max files etc) in `plugins\MidiPlayer\config.yml`

Would reccomend only allowing Staff or Donators using this for storage and security reasons (though, commands are secured and verified so as to not allow abuse)

Each user gets their own upload folder in `midi\uploads\player_name\` (created on upload)

commands:
```
midiupload URL - uploads a midi file by url
midilist [page optional] - lists uploads, paged
midirename (index/filename) (newname) - renames file from A to B
mididelete (index/filename) - Deletes uploaded midi file
```

