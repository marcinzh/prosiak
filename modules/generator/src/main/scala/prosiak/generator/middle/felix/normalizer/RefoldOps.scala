package prosiak.generator.middle.felix.normalizer
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.middle.felix.rx.Rx
import Rx._


private trait RefoldOps:
  def ctor(a: Rx, b: Rx): Rx
  def dtor(rx: Rx): Option[(Rx, Rx)]
  def charOp(a: FuzzyChar, b: FuzzyChar): FuzzyChar


private object RefoldOps:
  trait And extends RefoldOps:
    override def ctor(a: Rx, b: Rx) = Rx.And(a, b)
    override def dtor(rx: Rx) = rx match { case Rx.And(a, b) => Some((a, b)); case _ => None }
    override def charOp(a: FuzzyChar, b: FuzzyChar) = a & b

  trait Or extends RefoldOps:
    override def ctor(a: Rx, b: Rx) = Rx.Or(a, b)
    override def dtor(rx: Rx) = rx match { case Rx.Or(a, b) => Some((a, b)); case _ => None }
    override def charOp(a: FuzzyChar, b: FuzzyChar) = a | b
