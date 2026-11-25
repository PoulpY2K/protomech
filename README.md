# Protomech

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## Scout model

Open [art/scout.bbmodel](blockbench/scout.bbmodel) in Blockbench and edit the geometry there. Use **File → Export → Export Bedrock Geometry** to replace `src/client/resources/assets/protomech/geckolib/models/entity/scout.geo.json`. If you paint the model, use **Save As** on the texture to replace `src/client/resources/assets/protomech/textures/entity/scout.png`.

GeckoLib reads the Bedrock Geometry file format and renders it in Minecraft Java Edition. Install the Fabric build of GeckoLib on clients and dedicated servers alongside Protomech. The Gradle development runs already include it.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
