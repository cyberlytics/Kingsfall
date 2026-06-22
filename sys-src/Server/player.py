
"""
This class represents a player in game 
"""
from gold_mine import Gold_Mine
class Player:
    def __init__(self, castle_skin, unit_skin):
        self.player_id = None
        self.castle_skin = castle_skin
        self.unit_skin = unit_skin
        self.units = []
        self.castle = None
        self.gold_amount = 20
        self.gold_mines=[]
        
    def update_gold_mines(self):
        for mines in self.gold_mines:
            self.gold_amount += mines.update()

    def add_gold_mine(self):
        self.gold_mines.append(Gold_Mine())