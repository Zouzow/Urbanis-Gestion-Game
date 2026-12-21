<?xml version="1.0" encoding="UTF-8"?>
<!-- TEMPORARY TILESET: branch temp-map-do-not-merge, never merge into main. -->
<tileset version="1.10" tiledversion="1.12.2" name="temp_tiles" tilewidth="64" tileheight="64" tilecount="6" columns="0">
 <grid orientation="orthogonal" width="1" height="1"/>
 <tile id="0">
  <properties>
   <property name="id" value="LAND"/>
   <property name="layer" type="int" value="0"/>
  </properties>
  <image source="../tiles/land_tile.png" width="64" height="48"/>
 </tile>
 <tile id="1">
  <properties>
   <property name="id" value="WATER"/>
   <property name="layer" type="int" value="0"/>
  </properties>
  <image source="../tiles/water_tile.png" width="64" height="48"/>
 </tile>
 <tile id="2">
  <properties>
   <property name="id" value="CONCRETE"/>
   <property name="layer" type="int" value="1"/>
   <property name="price" type="int" value="10"/>
   <property name="requiredGround" value="LAND"/>
  </properties>
  <image source="../tiles/temp_concrete.png" width="64" height="36"/>
 </tile>
 <tile id="3">
  <properties>
   <property name="id" value="BRIDGE"/>
   <property name="layer" type="int" value="1"/>
   <property name="price" type="int" value="25"/>
   <property name="requiredGround" value="WATER"/>
  </properties>
  <image source="../tiles/temp_bridge.png" width="64" height="38"/>
 </tile>
 <tile id="4">
  <properties>
   <property name="id" value="FIELD"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="15"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="EMPTY"/>
   <property name="income" type="int" value="2"/>
  </properties>
  <image source="../tiles/temp_field.png" width="64" height="34"/>
 </tile>
 <tile id="5">
  <properties>
   <property name="id" value="HOUSE"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="40"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="CONCRETE"/>
   <property name="income" type="int" value="5"/>
  </properties>
  <image source="../tiles/temp_house.png" width="64" height="64"/>
 </tile>
</tileset>
