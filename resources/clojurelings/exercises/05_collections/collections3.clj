(ns clojurelings.collections3
  (:require [clojure.set :as set]
            [clojure.test :refer [deftest is]]))

;; In Clojure, keywords, maps, and sets can all be called as functions!
;; - `(:role user)` looks up `:role` in `user`
;; - `(#{:admin :owner} role)` returns `role` if in the set, else `nil`

;; TODO: Return all `:name` values from `users` using a keyword as the fn.
(defn user-names [users]
  (mapv ___ users))

;; TODO: Return true if `role` is in `#{:admin :owner}`.
(defn privileged? [role]
  (boolean (___ role)))

;; TODO: Return roles present in `required` that are missing from `granted`.
(defn missing-roles [required granted]
  ___)

;; Don't change the tests below!
(deftest keywords-and-sets-test
  (is (= ["Ada" "Grace"]
         (user-names [{:name "Ada"} {:name "Grace"}])))
  (is (true? (privileged? :admin)))
  (is (true? (privileged? :owner)))
  (is (false? (privileged? :viewer)))
  (is (= #{:write :deploy}
         (missing-roles #{:read :write :deploy} #{:read :audit}))))
