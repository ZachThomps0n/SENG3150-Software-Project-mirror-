<script setup lang="ts">
import { computed, ref } from "vue";

type Cell = {
  key: string;
  date: Date;
  day: number;
  inMonth: boolean;
  isToday: boolean;
  isSelected: boolean;
};

const today = new Date();
const current = ref(new Date(today.getFullYear(), today.getMonth(), 1));
const selected = ref(
  new Date(today.getFullYear(), today.getMonth(), today.getDate()),
);

const daysOfWeek = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];

const year = computed(() => current.value.getFullYear());
const month = computed(() => current.value.getMonth());

const monthLabel = computed(() =>
  current.value.toLocaleString(undefined, { month: "long" }),
);

function startOfMonth(d: Date) {
  return new Date(d.getFullYear(), d.getMonth(), 1);
}
function endOfMonth(d: Date) {
  return new Date(d.getFullYear(), d.getMonth() + 1, 0);
}
function sameDay(a: Date, b: Date) {
  return (
    a.getFullYear() === b.getFullYear() &&
    a.getMonth() === b.getMonth() &&
    a.getDate() === b.getDate()
  );
}

// Monday-start week index: Mon=0 ... Sun=6
function mondayIndex(d: Date) {
  const js = d.getDay(); // Sun=0..Sat=6
  return (js + 6) % 7;
}

const cells = computed<Cell[]>(() => {
  const first = startOfMonth(current.value);
  const last = endOfMonth(current.value);

  const leading = mondayIndex(first);
  const totalDaysInMonth = last.getDate();

  const result: Cell[] = [];

  // Previous month filler
  const prevMonthLast = endOfMonth(new Date(year.value, month.value - 1, 1));
  for (let i = leading; i > 0; i--) {
    const day = prevMonthLast.getDate() - i + 1;
    const date = new Date(year.value, month.value - 1, day);
    result.push({
      key: `p-${date.toISOString()}`,
      date,
      day,
      inMonth: false,
      isToday: sameDay(date, today),
      isSelected: sameDay(date, selected.value),
    });
  }

  // Current month
  for (let day = 1; day <= totalDaysInMonth; day++) {
    const date = new Date(year.value, month.value, day);
    result.push({
      key: `c-${date.toISOString()}`,
      date,
      day,
      inMonth: true,
      isToday: sameDay(date, today),
      isSelected: sameDay(date, selected.value),
    });
  }

  // Trailing filler to complete weeks (42 cells = 6 rows)
  while (result.length % 7 !== 0) {
    const day = result.length - (leading + totalDaysInMonth) + 1;
    const date = new Date(year.value, month.value + 1, day);
    result.push({
      key: `n-${date.toISOString()}`,
      date,
      day: date.getDate(),
      inMonth: false,
      isToday: sameDay(date, today),
      isSelected: sameDay(date, selected.value),
    });
  }

  // Keeps a consistent 6-week grid (optional but looks nice)
  while (result.length < 42) {
    const lastCell = result[result.length - 1]!.date;
    const next = new Date(lastCell);
    next.setDate(next.getDate() + 1);
    result.push({
      key: `x-${next.toISOString()}`,
      date: next,
      day: next.getDate(),
      inMonth: false,
      isToday: sameDay(next, today),
      isSelected: sameDay(next, selected.value),
    });
  }

  return result;
});

function prevMonth() {
  current.value = new Date(year.value, month.value - 1, 1);
}
function nextMonth() {
  current.value = new Date(year.value, month.value + 1, 1);
}
function selectDate(d: Date) {
  selected.value = new Date(d.getFullYear(), d.getMonth(), d.getDate());
}

const selectedLabel = computed(() =>
  selected.value.toLocaleDateString(undefined, {
    weekday: "long",
    year: "numeric",
    month: "long",
    day: "numeric",
  }),
);
</script>
<template>
  <section class="cal">
    <header class="cal__header">
      <button
        class="cal__navBtn"
        type="button"
        @click="prevMonth"
        aria-label="Previous month"
      >
        ‹
      </button>

      <div class="cal__title">
        <div class="cal__month">{{ monthLabel }}</div>
        <div class="cal__year">{{ year }}</div>
      </div>

      <button
        class="cal__navBtn"
        type="button"
        @click="nextMonth"
        aria-label="Next month"
      >
        ›
      </button>
    </header>

    <div class="cal__grid cal__dow">
      <div v-for="d in daysOfWeek" :key="d" class="cal__dowCell">{{ d }}</div>
    </div>

    <div class="cal__grid cal__days">
      <button
        v-for="cell in cells"
        :key="cell.key"
        class="cal__day"
        :class="{
          'cal__day--muted': !cell.inMonth,
          'cal__day--today': cell.isToday,
          'cal__day--selected': cell.isSelected,
        }"
        type="button"
        @click="selectDate(cell.date)"
      >
        <div class="cal__dayNum">{{ cell.day }}</div>
      </button>
    </div>

    <div class="cal__selected">
      Selected: <strong>{{ selectedLabel }}</strong>
    </div>
  </section>
</template>

<style scoped>
/* Works with global theme; looks good on light backgrounds */
.cal {
  background: #ffffff;
  border: 1px solid rgba(15, 23, 42, 0.1);
  border-radius: 16px;
  padding: 14px;
  box-shadow: 0 10px 30px rgba(2, 8, 23, 0.08);
}

.cal__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 12px;
}

.cal__navBtn {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #fff;
  cursor: pointer;
  font-size: 18px;
  font-weight: 900;
  color: #1d4ed8;
}

.cal__navBtn:hover {
  background: rgba(29, 78, 216, 0.08);
}

.cal__title {
  text-align: center;
  line-height: 1.1;
}

.cal__month {
  font-weight: 900;
  color: #0f172a;
}

.cal__year {
  font-size: 12px;
  color: #64748b;
  font-weight: 700;
}

.cal__grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.cal__dow {
  margin-bottom: 8px;
}

.cal__dowCell {
  text-align: center;
  font-size: 12px;
  font-weight: 900;
  color: #64748b;
}

.cal__days {
  margin-bottom: 10px;
}

.cal__day {
  border: 1px solid rgba(15, 23, 42, 0.08);
  background: #fff;
  border-radius: 14px;
  height: 54px;
  cursor: pointer;
  padding: 8px;
  text-align: left;
  transition:
    background 0.12s ease,
    transform 0.12s ease;
}

.cal__day:hover {
  background: rgba(29, 78, 216, 0.06);
  transform: translateY(-1px);
}

.cal__dayNum {
  font-weight: 900;
  color: #0f172a;
}

.cal__day--muted .cal__dayNum {
  color: rgba(15, 23, 42, 0.35);
}

.cal__day--today {
  border-color: rgba(29, 78, 216, 0.55);
  box-shadow: 0 0 0 3px rgba(29, 78, 216, 0.14);
}

.cal__day--selected {
  background: rgba(29, 78, 216, 0.12);
  border-color: rgba(29, 78, 216, 0.35);
}

.cal__selected {
  font-size: 13px;
  color: #64748b;
}
</style>
