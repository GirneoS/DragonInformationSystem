export const COLORS = {
  RED: 'RED',
  BLUE: 'BLUE',
  ORANGE: 'ORANGE',
  BROWN: 'BROWN'
};

export const NATIONALITIES = {
  UNITED_KINGDOM: 'UNITED_KINGDOM',
  USA: 'USA',
  GERMANY: 'GERMANY',
  SPAIN: 'SPAIN'
};

export const DRAGON_CHARACTERS = {
  WISE: 'WISE',
  GOOD: 'GOOD',
  CHAOTIC_EVIL: 'CHAOTIC_EVIL'
};

export const DRAGON_TYPES = {
  WATER: 'WATER',
  UNDERGROUND: 'UNDERGROUND',
  AIR: 'AIR',
  FIRE: 'FIRE'
};

// Dragon model
export class Dragon {
  constructor(data = {}) {
    this.id = data.id || null;
    this.name = data.name || '';
    this.coordinates = data.coordinates || { x: 0.0, y: 0.0 };
    this.creationDate = data.creationDate || new Date().toISOString().split('T')[0];
    this.cave = data.cave || null;
    this.killer = data.killer || null;
    this.age = data.age || null;
    this.color = data.color || null;
    this.type = data.type || null;
    this.character = data.character || null;
    this.head = data.head || { size: 0, eyesCount: 0, toothCount: 0 };
    this.cave = data.cave || null;
    this.caveDepth = typeof data.cave_depth === 'number'
      ? data.cave_depth
      : (data.cave && typeof data.cave.depth === 'number' ? data.cave.depth : null);
  }
}

class Location {
  constructor(data = {}) {
    this.x = data?.x ?? null;
    this.y = data?.y ?? null;
    this.z = data?.z ?? null;
  }
}

// Person model
export class Person {
  constructor(data = {}) {
    this.id = data.id || null;
    this.name = data.name || '';
    this.eyeColor = data.eyeColor || null;
    this.hairColor = data.hairColor || null;
    this.location = new Location(data.location) || new Location();
    this.birthday = data.birthday || null;
    this.height = data.height || 0.0;
    this.nationality = data.nationality || null;
  }
}

// DragonCave model
export class DragonCave {
  constructor(data = {}) {
    this.id = data.id || null;
    this.depth = data.depth || 0.0;
  }
}
