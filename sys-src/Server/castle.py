
"""
This class represents a castle
"""

class Castle:
    def __init__(self,pos_x,pos_y,team):
        self.health = 50
        self.pos_x = pos_x
        self.pos_y = pos_y
        self.team = team
        self.units = []