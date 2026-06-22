import math
import random


"""
This class represents a unit 
"""
class Unit:
    UNIT_PRICE = 20
    def __init__(self,id,pos_x,pos_y,target_x, target_y, team):
        self.damage = 5
        self.health = 10
        self.speed = 100
        self.id = id
        self.has_attacked = False
        self.state = "DEFAULT"
        self.team = team
        self.pos_x = pos_x + random.uniform(0, 50)
        self.pos_y = pos_y + random.uniform(0, 50)
        self.set_target(target_x, target_y)

    def set_target(self,target_x, target_y):
        self.target_x = target_x+random.uniform(0, 50)
        self.target_y = target_y+random.uniform(0, 50)


    def move(self, tick_duration):
        self.is_moving = True
        distance_to_target = math.dist((self.pos_x,self.pos_y), (self.target_x, self.target_y))
        if distance_to_target<= 0.01:
            self.pos_x=self.target_x
            self.pos_y = self.target_y
            self.has_attacked = False
            self.is_attacking = False
            self.state = "IDLE"
            return
        direction_vector_x = self.target_x- self.pos_x
        direction_vector_y =self.target_y - self.pos_y
        direction_vector_x_norm =direction_vector_x /distance_to_target
        direction_vector_y_norm = direction_vector_y / distance_to_target
        step_x=direction_vector_x_norm*self.speed*tick_duration
        step_y= direction_vector_y_norm* self.speed *tick_duration
        
        step_distance = math.sqrt(step_x**2 + step_y**2)
        if step_distance >=distance_to_target:
            self.pos_x =self.target_x
            self.pos_y =self.target_y
        else:
            self.pos_x +=step_x
            self.pos_y +=step_y
        self.state = "MOVING"