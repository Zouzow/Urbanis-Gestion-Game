<?xml version="1.0" encoding="UTF-8"?>
<tileset version="1.10" tiledversion="1.12.2" name="advanced_first_tileset" tilewidth="64" tileheight="112" tilecount="14" columns="0">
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
   <property name="income" type="int" value="0"/>
   <property name="layer" type="int" value="1"/>
   <property name="price" type="int" value="20"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="EMPTY"/>
  </properties>
  <image source="../tiles/concrete_slab.png" width="64" height="36"/>
 </tile>
 <tile id="3">
  <properties>
   <property name="id" value="BRIDGE"/>
   <property name="income" type="int" value="0"/>
   <property name="layer" type="int" value="1"/>
   <property name="price" type="int" value="35"/>
   <property name="requiredGround" value="WATER"/>
   <property name="requiredInfra" value="EMPTY"/>
  </properties>
  <image source="../tiles/bridge.png" width="64" height="36"/>
 </tile>
 <tile id="4">
  <properties>
   <property name="id" value="FARM"/>
   <property name="income" type="int" value="10"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="50"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="EMPTY"/>
  </properties>
  <image source="../tiles/farm.png" width="64" height="48"/>
 </tile>
 <tile id="5">
  <properties>
   <property name="id" value="TREE"/>
   <property name="income" type="int" value="0"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="10"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="EMPTY"/>
  </properties>
  <image source="../tiles/tree.png" width="64" height="64"/>
 </tile>
 <tile id="6">
  <properties>
   <property name="id" value="HOUSE"/>
   <property name="income" type="int" value="20"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="100"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="CONCRETE"/>
  </properties>
  <image source="../tiles/house.png" width="64" height="72"/>
 </tile>
 <tile id="7">
  <properties>
   <property name="id" value="SKYSCRAPER"/>
   <property name="income" type="int" value="80"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="350"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="CONCRETE"/>
  </properties>
  <image source="../tiles/skyscraper.png" width="64" height="112"/>
 </tile>
 <tile id="8">
  <properties>
   <property name="id" value="PARK"/>
   <property name="income" type="int" value="0"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="40"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="CONCRETE"/>
  </properties>
  <image source="../tiles/park.png" width="64" height="40"/>
 </tile>
 <tile id="9">
  <properties>
   <property name="id" value="FOUNTAIN"/>
   <property name="income" type="int" value="0"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="80"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="CONCRETE"/>
  </properties>
  <image source="../tiles/fountain.png" width="64" height="60"/>
 </tile>
 <tile id="10">
  <properties>
   <property name="id" value="STATUE"/>
   <property name="income" type="int" value="0"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="150"/>
   <property name="requiredGround" value="LAND"/>
   <property name="requiredInfra" value="CONCRETE"/>
  </properties>
  <image source="../tiles/statue.png" width="64" height="72"/>
 </tile>
 <tile id="11">
  <properties>
   <property name="id" value="PIER_BOOTH"/>
   <property name="income" type="int" value="25"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="120"/>
   <property name="requiredGround" value="WATER"/>
   <property name="requiredInfra" value="BRIDGE"/>
  </properties>
  <image source="../tiles/pier_booth.png" width="64" height="64"/>
 </tile>
 <tile id="12">
  <properties>
   <property name="id" value="DOCK_CRANE"/>
   <property name="income" type="int" value="45"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="220"/>
   <property name="requiredGround" value="WATER"/>
   <property name="requiredInfra" value="BRIDGE"/>
  </properties>
  <image source="../tiles/dock_crane.png" width="64" height="76"/>
 </tile>
 <tile id="13">
  <properties>
   <property name="id" value="LIGHTHOUSE"/>
   <property name="income" type="int" value="90"/>
   <property name="layer" type="int" value="2"/>
   <property name="price" type="int" value="400"/>
   <property name="requiredGround" value="WATER"/>
   <property name="requiredInfra" value="BRIDGE"/>
  </properties>
  <image source="../tiles/lighthouse.png" width="64" height="96"/>
 </tile>
</tileset>
