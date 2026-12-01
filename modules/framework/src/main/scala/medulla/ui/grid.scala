package medulla.ui.grid

import com.raquo.laminar.api.L.*
import org.scalajs.dom
import org.scalajs.dom.DragEvent
import scala.util.Try

trait GridItem[ID, STATE] {
  def id    : ID
  def state : STATE
}

case class Lane[STATE](state: STATE, label: String)
case class ItemToLane[ID, STATE, ITEM <: GridItem[ID, STATE]](evt: DragEvent, item: ITEM, to: Lane[STATE])

trait GridHandler[ID, STATE, ITEM <: GridItem[ID, STATE]] {
  def isTransitionAllowed(ctx: ItemToLane[ID, STATE, ITEM]): Boolean
  def updateStatus(ctx: ItemToLane[ID, STATE, ITEM]): EventStream[Try[ITEM]]
}

abstract class Grid[ID, STATE, ITEM <: GridItem[ID, STATE]](
  lanes   : Seq[Lane[STATE]],
  items   : Var[Seq[ITEM]],
  handler : GridHandler[ID, STATE, ITEM]
) {

  private val dragging = Var(Option.empty[ITEM])
  private val triggers = new EventBus[ItemToLane[ID, STATE, ITEM]]()
  private val updates  = triggers.events.flatMapSwitch(handler.updateStatus)
  private val changes  = updates.filter(_.isSuccess).map(_.get).withCurrentValueOf(items).map(replaceItem)
  private val dropped  = triggers.events.mapTo(Option.empty[ITEM])

  val draggingNow: Signal[Option[ITEM]] = dragging.signal

  def replaceItem(item: ITEM, original: Seq[ITEM]): Seq[ITEM] = {
    original.map { it =>
      if it.id == item.id then item else it
    }
  }

  def renderCard(item: ITEM, dragging: Signal[Boolean]): HtmlElement

  def ammendBody(lane: Lane[STATE], body: HtmlElement): HtmlElement = body

  def renderLane(lane: Lane[STATE]) = {

    def whenDragOver(ctx: ItemToLane[ID, STATE, ITEM]) = {
      if handler.isTransitionAllowed(ctx) then ctx.evt.preventDefault() else ()
    }

    def enrich(lane: Lane[STATE])(it: EventStream[DragEvent]) = {
      it.withCurrentValueOf(dragging).distinct.collect {
        case (evt, Some(item)) => ItemToLane(evt, item, lane)
      }
    }

    def renderItem(id: ID, item: ITEM, itemSignal: Signal[ITEM]) = {

      def whenDragStarted(evt: DragEvent) = {
        evt.dataTransfer.effectAllowed = dom.DataTransferEffectAllowedKind.move
        dragging.set(Some(item))
      }

      val isDragging = dragging.signal.map(_.contains(item))

      div(
        draggable(true),
        onDragStart           --> whenDragStarted,
        onDragEnd.mapTo(None) --> dragging,
        child                 <-- itemSignal.map(renderCard(_, isDragging))
      )
    }

    val laneItems = items.signal.map(_.filter(_.state == lane.state))

    val header = {
      div(
        cls("flex items-center gap-2 mb-3"),
        h3(cls("text-base font-semibold text-ink"), lane.label),
        span(
          cls("text-xs font-medium text-muted bg-bg rounded-pill px-2 py-0.5 tabular-nums"),
          text <-- laneItems.map(_.length)
        ),
      )
    }

    val body = {
      div(
        cls("flex flex-col gap-3 flex-1 min-h-0 overflow-y-auto"),
        onDragOver.compose(enrich(lane)) --> whenDragOver,
        onDrop    .compose(enrich(lane)) --> triggers,
        children <-- laneItems.split(_.id) { renderItem },
      )
    }

    sectionTag(
      cls("flex flex-col min-w-0 min-h-0 h-full"),
      commentNode(s"Lane '${lane.state}' START"),
      header,
      ammendBody(lane, body),
      commentNode(s"Lane '${lane.state}' END"),
    )
  }

  def render = {
    div(
      cls(s"grid grid-cols-${lanes.length} gap-5 min-h-full"),
      lanes.map(renderLane),
      changes --> items,
      dropped --> dragging,
    )
  }
}

