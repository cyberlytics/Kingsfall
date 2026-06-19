

class Player:
    def __init__(self, castle_skin, unit_skin):
        self.player_id = None
        self.castle_skin = castle_skin
        self.unit_skin = unit_skin
        self.units = []
        self.castle = None
        self.gold_amount = 0
        self.gold_mines = 0
        self.destroyed_castles = 0
