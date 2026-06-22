"""
This class represents a goldmine 
"""
class Gold_Mine:
    GOLDMINE_PRICE = 50
    def __init__(self):
        self.gold_mine_tact = 0

    def update(self):
        gold_amount = 0
        self.gold_mine_tact+=1
        if(self.gold_mine_tact == 3):
            gold_amount+=1
            self.gold_mine_tact=0
        return gold_amount
    