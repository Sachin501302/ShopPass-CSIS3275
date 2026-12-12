<script setup>
import { RouterLink } from 'vue-router'
</script>

<template>
  <div class="landing">
    <header class="landing-nav">
      <div class="brand" style="color:var(--navy)">
        <div class="brand-mark">SP</div>
        <div>
          <strong>ShopPass</strong>
          <span style="color:#567068">Workshop booking that checks tickets first</span>
        </div>
      </div>
      <div class="actions">
        <RouterLink class="btn btn-secondary" to="/login">Sign in</RouterLink>
        <RouterLink class="btn btn-primary" to="/register">Create account</RouterLink>
      </div>
    </header>

    <section class="landing-hero">
      <div class="eyebrow">College & community shops</div>
      <h1>ShopPass</h1>
      <p class="lead">
        I built this so a bay is reserved only when your safety certifications
        cover every tool in that bay for the whole visit — not just when the clock looks free.
      </p>
      <div class="landing-actions">
        <RouterLink class="btn btn-primary" to="/register">Create a member account</RouterLink>
        <RouterLink class="btn btn-secondary" to="/login">Sign in to book</RouterLink>
      </div>

      <div class="landing-points">
        <div class="landing-point">
          <strong>Clearance first</strong>
          <span>Expired or missing tickets block the booking before you travel.</span>
        </div>
        <div class="landing-point">
          <strong>Honest schedule</strong>
          <span>Supervisors block unsafe bays and see who is on the floor today.</span>
        </div>
        <div class="landing-point">
          <strong>Written reasons</strong>
          <span>If a booking is cancelled, you get an in-app notice with why.</span>
        </div>
      </div>

      <div class="landing-glow" aria-hidden="true"></div>
    </section>
  </div>
</template>
