import { reactive } from 'vue'

export const COLORS = {
  NULL: null,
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
  NULL: null,
  WATER: 'WATER',
  UNDERGROUND: 'UNDERGROUND',
  AIR: 'AIR',
  FIRE: 'FIRE'
};

export class Coordinates {
  constructor(data = {}) {
    this.id = data?.id ?? null
    this.x = data?.x ?? null
    this.y = data?.y ?? null
  }
}

export class DragonHead {
  constructor(data = {}) {
    this.id = data?.id ?? null
    this.size = data?.size ?? null
    this.eyesCount = data?.eyesCount ?? null
    this.toothCount = data?.toothCount ?? null
  }
}

export class Location {
  constructor(data = {}) {
    this.id = data?.id ?? null
    this.x = data?.x ?? null
    this.y = data?.y ?? null
    this.z = data?.z ?? null
  }
}

const createStore = () => reactive([])

export const coordinatesStore = createStore()
export const dragonHeadStore = createStore()
export const locationStore = createStore()

const isSameCoordinate = (a, b) => a.x === b.x && a.y === b.y
const isSameHead = (a, b) => a.size === b.size && a.eyesCount === b.eyesCount && a.toothCount === b.toothCount
const isSameLocation = (a, b) => a.x === b.x && a.y === b.y && a.z === b.z

const pushUnique = (store, item, comparator) => {
  if (item === null || item === undefined) return
  const exists = store.some((stored) => comparator(stored, item))
  if (!exists) {
    store.push(item)
  }
}

export class Dragon {
  constructor(data = {}) {
    this.id = data.id || null;
    this.name = data.name || '';
    this.coordinates = data.coordinates instanceof Coordinates ? data.coordinates : new Coordinates(data.coordinates);
    pushUnique(coordinatesStore, this.coordinates, isSameCoordinate);
    this.creationDate = data.creationDate || new Date().toISOString().split('T')[0];
    this.cave = data.cave || null;
    this.killer = data.killer || null;
    this.age = data.age || null;
    this.color = data.color || null;
    this.type = data.type || null;
    this.character = data.character || null;
    this.head = data.head instanceof DragonHead ? data.head : new DragonHead(data.head);
    pushUnique(dragonHeadStore, this.head, isSameHead);
    this.cave = data.cave || null;
    this.caveDepth = typeof data.cave_depth === 'number'
      ? data.cave_depth
      : (data.cave && typeof data.cave.depth === 'number' ? data.cave.depth : null);
  }
}

export class Person {
  constructor(data = {}) {
    this.id = data.id || null;
    this.name = data.name || '';
    this.eyeColor = data.eyeColor || null;
    this.hairColor = data.hairColor || null;
    this.location = data.location instanceof Location ? data.location : new Location(data.location);
    pushUnique(locationStore, this.location, isSameLocation);
    this.birthday = data.birthday || null;
    this.height = data.height || 0.0;
    this.nationality = data.nationality || null;
  }
}

export class DragonCave {
  constructor(data = {}) {
    this.id = data.id || null;
    this.depth = data?.depth ?? null;
  }
}
