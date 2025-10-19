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
    this.coordinates = data.coordinates || { x_coordinate: 0.0, y_coordinate: 0.0 };
    this.creation_date = data.creation_date || new Date().toISOString().split('T')[0];
    this.cave_id = data.cave_id || null;
    this.killer_id = data.killer_id || null;
    this.age = data.age || null;
    this.color = data.color || null;
    this.dragon_type = data.dragon_type || null;
    this.dragon_character = data.dragon_character || null;
    this.dragon_head = data.dragon_head || { head_size: 0, eyes_count: 0, tooth_count: 0 };
  }
}

class Location {
  constructor(data = {}) {
    this.x = data.x || 0.0;
    this.y = data.y || 0.0;
    this.z = data.z || 0.0;
  }
}

// Person model
export class Person {
  constructor(data = {}) {
    console.log(data)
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